#!/usr/bin/env groovy
// Builds the Shindo icon font from SVG files and generates the Kotlin mapping (Icons.kt). Only needs Groovy.
//
// Input:
//   scripts/icons/svg/<category>/<name>.svg   one icon per file, the folder is its category (root files go to "misc")
//   scripts/icons/codepoints.json             code point registry, new icons are added automatically
//
// Output:
//   src/main/resources/assets/minecraft/shindo/fonts/Icons.ttf
//   src/main/kotlin/com/shindoclient/management/nanovg/font/Icons.kt
//
// Usage (from the module root):
//   groovy scripts/generate_icons.groovy              # build the font
//   groovy scripts/generate_icons.groovy --check      # fail if the generated files are outdated
//   groovy scripts/generate_icons.groovy --extract    # export the glyphs of the current Icons.ttf to SVG
//   groovy scripts/generate_icons.groovy --extract --force
//
// SVG support: path, rect, circle, ellipse, line, polyline, polygon, g, transform, fill, stroke, fill-rule.
// Colors are ignored: anything painted becomes solid. Text, masks, clip paths, gradients as shapes and <use> are rejected.
//
// Every icon is scaled so that its artwork (not its viewBox) fills DEFAULT_SIZE of the em square, centered.
// Override it per icon with data-size on the root element, e.g. <svg data-size="0.8" ...>.
//
// Code points are permanent: a removed icon keeps its slot reserved. To rename an icon and keep its code point,
// rename both the file and its key in codepoints.json.

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import groovy.transform.Field

import javax.xml.parsers.DocumentBuilderFactory
import java.awt.BasicStroke
import java.awt.Font
import java.awt.font.FontRenderContext
import java.awt.geom.AffineTransform
import java.awt.geom.Area
import java.awt.geom.Ellipse2D
import java.awt.geom.Path2D
import java.awt.geom.PathIterator
import java.awt.geom.RoundRectangle2D
import java.nio.ByteBuffer
import java.util.regex.Pattern

@Field final int EM = 1000
@Field final double DEFAULT_SIZE = 0.875d
@Field final int BLOCK = 0x100
@Field final int PUA_START = 0xF000
@Field final int PUA_END = 0xF8FF
@Field final Pattern NUMBER = Pattern.compile('[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?')

void fail(String message) {
    System.err.println(message)
    System.exit(1)
}

// ---------------------------------------------------------------- SVG

double[] numbers(String text) {
    def matcher = NUMBER.matcher(text ?: '')
    def result = []
    while (matcher.find()) result << Double.parseDouble(matcher.group())
    result as double[]
}

double length(String text, double fallback) {
    def values = numbers(text)
    values.length ? values[0] : fallback
}

Path2D.Double parsePath(String data, int windingRule) {
    def path = new Path2D.Double(windingRule)
    int pos = 0
    int size = data.length()
    def skip = { while (pos < size && (Character.isWhitespace(data.charAt(pos)) || data.charAt(pos) == (',' as char))) pos++ }
    def number = {
        skip()
        def matcher = NUMBER.matcher(data)
        matcher.region(pos, size)
        if (!matcher.lookingAt()) throw new IllegalArgumentException("Invalid path data near index ${pos}")
        pos = matcher.end()
        Double.parseDouble(matcher.group())
    }
    def flag = {
        skip()
        def c = data.charAt(pos++)
        if (c != ('0' as char) && c != ('1' as char)) throw new IllegalArgumentException("Invalid arc flag near index ${pos}")
        c == ('1' as char)
    }

    double x = 0, y = 0, startX = 0, startY = 0, cubicX = 0, cubicY = 0, quadX = 0, quadY = 0
    String command = null
    String previous = ''
    boolean closed = false
    while (true) {
        skip()
        if (pos >= size) break
        if (Character.isLetter(data.charAt(pos))) command = data.substring(pos, ++pos)
        else if (command == null || command.equalsIgnoreCase('z')) throw new IllegalArgumentException("Invalid path data near index ${pos}")

        String type = command.toUpperCase()
        boolean relative = command != type
        double baseX = relative ? x : 0
        double baseY = relative ? y : 0
        if (closed && type != 'M' && type != 'Z') path.moveTo(x, y)
        closed = false

        switch (type) {
            case 'M':
                x = baseX + number(); y = baseY + number()
                path.moveTo(x, y)
                startX = x; startY = y
                command = relative ? 'l' : 'L'
                break
            case 'L':
                x = baseX + number(); y = baseY + number()
                path.lineTo(x, y)
                break
            case 'H':
                x = baseX + number()
                path.lineTo(x, y)
                break
            case 'V':
                y = baseY + number()
                path.lineTo(x, y)
                break
            case 'C':
            case 'S':
                double x1, y1
                if (type == 'C') {
                    x1 = baseX + number(); y1 = baseY + number()
                } else {
                    boolean smooth = previous == 'C' || previous == 'S'
                    x1 = smooth ? 2 * x - cubicX : x
                    y1 = smooth ? 2 * y - cubicY : y
                }
                cubicX = baseX + number(); cubicY = baseY + number()
                x = baseX + number(); y = baseY + number()
                path.curveTo(x1, y1, cubicX, cubicY, x, y)
                break
            case 'Q':
            case 'T':
                if (type == 'Q') {
                    quadX = baseX + number(); quadY = baseY + number()
                } else {
                    boolean smooth = previous == 'Q' || previous == 'T'
                    quadX = smooth ? 2 * x - quadX : x
                    quadY = smooth ? 2 * y - quadY : y
                }
                x = baseX + number(); y = baseY + number()
                path.quadTo(quadX, quadY, x, y)
                break
            case 'A':
                double rx = number(), ry = number(), rotation = number()
                boolean large = flag(), sweep = flag()
                double endX = baseX + number(), endY = baseY + number()
                arcTo(path, x, y, rx, ry, rotation, large, sweep, endX, endY)
                x = endX; y = endY
                break
            case 'Z':
                path.closePath()
                x = startX; y = startY
                closed = true
                break
            default:
                throw new IllegalArgumentException("Unknown path command ${command}")
        }
        previous = type
    }
    path
}

void arcTo(Path2D.Double path, double x1, double y1, double rx, double ry, double degrees, boolean large, boolean sweep, double x2, double y2) {
    if (x1 == x2 && y1 == y2) return
    rx = Math.abs(rx)
    ry = Math.abs(ry)
    if (rx == 0 || ry == 0) {
        path.lineTo(x2, y2)
        return
    }
    double phi = Math.toRadians(degrees), cos = Math.cos(phi), sin = Math.sin(phi)
    double dx = (x1 - x2) / 2, dy = (y1 - y2) / 2
    double px = cos * dx + sin * dy, py = -sin * dx + cos * dy
    double lambda = px * px / (rx * rx) + py * py / (ry * ry)
    if (lambda > 1) {
        rx *= Math.sqrt(lambda)
        ry *= Math.sqrt(lambda)
    }
    double denominator = rx * rx * py * py + ry * ry * px * px
    double factor = Math.sqrt(Math.max(0d, (rx * rx * ry * ry - denominator) / denominator)) * (large == sweep ? -1 : 1)
    double cpx = factor * rx * py / ry, cpy = -factor * ry * px / rx
    double cx = cos * cpx - sin * cpy + (x1 + x2) / 2, cy = sin * cpx + cos * cpy + (y1 + y2) / 2
    double start = Math.atan2((py - cpy) / ry, (px - cpx) / rx)
    double delta = Math.atan2((-py - cpy) / ry, (-px - cpx) / rx) - start
    if (sweep && delta < 0) delta += 2 * Math.PI
    if (!sweep && delta > 0) delta -= 2 * Math.PI

    int segments = Math.max(1, (int) Math.ceil(Math.abs(delta) / (Math.PI / 2) - 1e-9d))
    double step = delta / segments, k = 4d / 3d * Math.tan(step / 4)
    def point = { double u, double v -> [cx + cos * rx * u - sin * ry * v, cy + sin * rx * u + cos * ry * v] }
    for (int i = 0; i < segments; i++) {
        double a = start + i * step, b = a + step
        def c1 = point(Math.cos(a) - k * Math.sin(a), Math.sin(a) + k * Math.cos(a))
        def c2 = point(Math.cos(b) + k * Math.sin(b), Math.sin(b) - k * Math.cos(b))
        def end = i == segments - 1 ? [x2, y2] : point(Math.cos(b), Math.sin(b))
        path.curveTo(c1[0] as double, c1[1] as double, c2[0] as double, c2[1] as double, end[0] as double, end[1] as double)
    }
}

AffineTransform parseTransform(String text) {
    def result = new AffineTransform()
    def matcher = (text ?: '') =~ /(\w+)\s*\(([^)]*)\)/
    while (matcher.find()) {
        String name = matcher.group(1)
        double[] v = numbers(matcher.group(2))
        switch (name) {
            case 'translate': result.translate(v[0], v.length > 1 ? v[1] : 0d); break
            case 'scale': result.scale(v[0], v.length > 1 ? v[1] : v[0]); break
            case 'rotate':
                if (v.length > 2) result.rotate(Math.toRadians(v[0]), v[1], v[2])
                else result.rotate(Math.toRadians(v[0]))
                break
            case 'matrix': result.concatenate(new AffineTransform(v[0], v[1], v[2], v[3], v[4], v[5])); break
            case 'skewX': result.shear(Math.tan(Math.toRadians(v[0])), 0); break
            case 'skewY': result.shear(0, Math.tan(Math.toRadians(v[0]))); break
            default: throw new IllegalArgumentException("Unknown transform ${name}")
        }
    }
    result
}

Map styleOf(element, Map inherited) {
    def style = new HashMap(inherited)
    ['fill', 'fill-rule', 'stroke', 'stroke-width', 'stroke-linecap', 'stroke-linejoin', 'stroke-miterlimit', 'display', 'visibility'].each {
        if (element.hasAttribute(it)) style[it] = element.getAttribute(it).trim()
    }
    element.getAttribute('style').split(';').each {
        def pair = it.split(':', 2)
        if (pair.length == 2) style[pair[0].trim()] = pair[1].trim()
    }
    style
}

def shapeOf(element, int winding) {
    def a = { String name -> length(element.getAttribute(name), 0d) }
    switch (element.localName ?: element.tagName) {
        case 'path':
            return parsePath(element.getAttribute('d'), winding)
        case 'rect':
            double rx = element.hasAttribute('rx') ? a('rx') : a('ry')
            double ry = element.hasAttribute('ry') ? a('ry') : rx
            if (a('width') <= 0 || a('height') <= 0) return null
            return new RoundRectangle2D.Double(a('x'), a('y'), a('width'), a('height'), Math.min(rx * 2, a('width')), Math.min(ry * 2, a('height')))
        case 'circle':
            return new Ellipse2D.Double(a('cx') - a('r'), a('cy') - a('r'), a('r') * 2, a('r') * 2)
        case 'ellipse':
            return new Ellipse2D.Double(a('cx') - a('rx'), a('cy') - a('ry'), a('rx') * 2, a('ry') * 2)
        case 'line':
            def line = new Path2D.Double(winding)
            line.moveTo(a('x1'), a('y1'))
            line.lineTo(a('x2'), a('y2'))
            return line
        case 'polyline':
        case 'polygon':
            double[] points = numbers(element.getAttribute('points'))
            if (points.length < 4) return null
            def poly = new Path2D.Double(winding)
            poly.moveTo(points[0], points[1])
            for (int i = 2; i + 1 < points.length; i += 2) poly.lineTo(points[i], points[i + 1])
            if ((element.localName ?: element.tagName) == 'polygon') poly.closePath()
            return poly
    }
    null
}

void walk(element, AffineTransform parent, Map inherited, Area out) {
    String tag = element.localName ?: element.tagName
    if (tag in ['title', 'desc', 'metadata', 'defs', 'style', 'namedview']) return
    if (!(tag in ['svg', 'g', 'a', 'path', 'rect', 'circle', 'ellipse', 'line', 'polyline', 'polygon'])) {
        if (element.tagName.contains(':')) return
        throw new IllegalArgumentException("Unsupported element <${tag}>, convert it to a path first")
    }
    Map style = styleOf(element, inherited)
    if (style.display == 'none') return
    def transform = new AffineTransform(parent)
    transform.concatenate(parseTransform(element.getAttribute('transform')))

    if (tag in ['svg', 'g', 'a']) {
        for (def node = element.firstChild; node != null; node = node.nextSibling) {
            if (node.nodeType == 1) walk(node, transform, style, out)
        }
        return
    }
    if (style.visibility == 'hidden') return

    int winding = style['fill-rule'] == 'evenodd' ? Path2D.WIND_EVEN_ODD : Path2D.WIND_NON_ZERO
    def shape = shapeOf(element, winding)
    if (shape == null) return

    if (style.fill != 'none' && tag != 'line') {
        def filled = new Path2D.Double(winding)
        filled.append(shape.getPathIterator(transform), false)
        out.add(new Area(filled))
    }
    double width = length(style['stroke-width'] as String, 1d)
    if (style.stroke && style.stroke != 'none' && width > 0) {
        int cap = [round: BasicStroke.CAP_ROUND, square: BasicStroke.CAP_SQUARE].getOrDefault(style['stroke-linecap'], BasicStroke.CAP_BUTT)
        int join = [round: BasicStroke.JOIN_ROUND, bevel: BasicStroke.JOIN_BEVEL].getOrDefault(style['stroke-linejoin'], BasicStroke.JOIN_MITER)
        float miter = Math.max(1d, length(style['stroke-miterlimit'] as String, 4d)) as float
        def outline = new BasicStroke(width as float, cap, join, miter).createStrokedShape(shape)
        out.add(new Area(transform.createTransformedShape(outline)))
    }
}

double[] tightBounds(Area area) {
    double[] bounds = [Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE]
    double[] c = new double[6]
    for (def it = area.getPathIterator(null, 0.001d); !it.isDone(); it.next()) {
        if (it.currentSegment(c) == PathIterator.SEG_CLOSE) continue
        bounds[0] = Math.min(bounds[0], c[0]); bounds[1] = Math.min(bounds[1], c[1])
        bounds[2] = Math.max(bounds[2], c[0]); bounds[3] = Math.max(bounds[3], c[1])
    }
    bounds
}

Area readIcon(File file) {
    def factory = DocumentBuilderFactory.newInstance()
    factory.namespaceAware = true
    factory.setFeature('http://apache.org/xml/features/nonvalidating/load-external-dtd', false)
    factory.setFeature('http://xml.org/sax/features/external-general-entities', false)
    def root = factory.newDocumentBuilder().parse(file).documentElement

    def source = new Area()
    walk(root, new AffineTransform(), [:], source)
    if (source.isEmpty()) throw new IllegalArgumentException('nothing is painted')

    double[] b = tightBounds(source)
    double size = root.hasAttribute('data-size') ? Double.parseDouble(root.getAttribute('data-size')) : DEFAULT_SIZE
    if (size <= 0 || size > 1) throw new IllegalArgumentException('data-size must be between 0 and 1')
    double scale = size * EM / Math.max(b[2] - b[0], b[3] - b[1])

    def transform = new AffineTransform()
    transform.translate(EM / 2d, EM / 2d)
    transform.scale(scale, -scale)
    transform.translate(-(b[0] + b[2]) / 2d, -(b[1] + b[3]) / 2d)
    source.createTransformedArea(transform)
}

// ---------------------------------------------------------------- TrueType outlines

double[] mid(double[] a, double[] b) {
    [(a[0] + b[0]) / 2d, (a[1] + b[1]) / 2d] as double[]
}

void cubicToQuads(double[] p0, double[] p1, double[] p2, double[] p3, int depth, List out) {
    double ex = p3[0] - 3 * p2[0] + 3 * p1[0] - p0[0]
    double ey = p3[1] - 3 * p2[1] + 3 * p1[1] - p0[1]
    if (depth >= 8 || Math.hypot(ex, ey) * Math.sqrt(3) / 36 <= 0.6d) {
        double[] control = [(3 * (p1[0] + p2[0]) - p0[0] - p3[0]) / 4, (3 * (p1[1] + p2[1]) - p0[1] - p3[1]) / 4]
        out << [control, p3]
        return
    }
    def a = mid(p0, p1), b = mid(p1, p2), c = mid(p2, p3)
    def d = mid(a, b), e = mid(b, c), f = mid(d, e)
    cubicToQuads(p0, a, d, f, depth + 1, out)
    cubicToQuads(f, e, c, p3, depth + 1, out)
}

// Each contour is a list of [x, y, onCurve].
List contoursOf(Area area) {
    def contours = []
    List current = null
    double[] last = null
    double[] c = new double[6]
    def point = { double[] p, boolean on -> [Math.round(p[0]) as int, Math.round(p[1]) as int, on] }
    def finish = {
        if (current != null) {
            if (current.size() > 1 && current[0][0] == current[-1][0] && current[0][1] == current[-1][1] && current[-1][2]) current.remove(current.size() - 1)
            def clean = []
            current.each { if (!clean || clean[-1] != it) clean << it }
            if (clean.size() > 2) contours << clean
            current = null
        }
    }
    for (def it = area.getPathIterator(null); !it.isDone(); it.next()) {
        int type = it.currentSegment(c)
        if (type == PathIterator.SEG_MOVETO) {
            finish()
            last = [c[0], c[1]] as double[]
            current = [point(last, true)]
        } else if (type == PathIterator.SEG_LINETO) {
            last = [c[0], c[1]] as double[]
            current << point(last, true)
        } else if (type == PathIterator.SEG_QUADTO) {
            current << point([c[0], c[1]] as double[], false)
            last = [c[2], c[3]] as double[]
            current << point(last, true)
        } else if (type == PathIterator.SEG_CUBICTO) {
            def quads = []
            cubicToQuads(last, [c[0], c[1]] as double[], [c[2], c[3]] as double[], [c[4], c[5]] as double[], 0, quads)
            quads.each { q ->
                current << point(q[0] as double[], false)
                current << point(q[1] as double[], true)
            }
            last = [c[4], c[5]] as double[]
        } else {
            finish()
        }
    }
    finish()
    orient(contours)
}

// TrueType fills with the non-zero rule: outer contours must be clockwise and holes counter-clockwise (y up).
List orient(List contours) {
    def shapes = contours.collect { contour ->
        def path = new Path2D.Double()
        path.moveTo(contour[0][0] as double, contour[0][1] as double)
        contour.tail().each { path.lineTo(it[0] as double, it[1] as double) }
        path.closePath()
        path
    }
    contours.withIndex().collect { contour, i ->
        def probes = contour.findAll { it[2] }.take(5)
        int depth = (0..<contours.size()).count { j ->
            j != i && probes.count { shapes[j].contains(it[0] as double, it[1] as double) } * 2 > probes.size()
        } as int
        long area = 0
        int n = contour.size()
        for (int k = 0; k < n; k++) {
            def a = contour[k], b = contour[(k + 1) % n]
            area += (long) a[0] * b[1] - (long) b[0] * a[1]
        }
        boolean clockwise = area < 0
        clockwise == (depth % 2 == 0) ? contour : contour.reverse()
    }
}

// ---------------------------------------------------------------- TrueType writer

byte[] bytes(Closure body) {
    def buffer = new ByteArrayOutputStream()
    def out = new DataOutputStream(buffer)
    body(out)
    out.flush()
    buffer.toByteArray()
}

long checksum(byte[] data) {
    long sum = 0
    for (int i = 0; i < data.length; i += 4) {
        long word = 0
        for (int k = 0; k < 4; k++) word = (word << 8) | (i + k < data.length ? data[i + k] & 0xFF : 0)
        sum = (sum + word) & 0xFFFFFFFFL
    }
    sum
}

int[] boundsOf(List contours) {
    if (!contours) return [0, 0, 0, 0] as int[]
    def points = contours.collectMany { it }
    [points*.getAt(0).min(), points*.getAt(1).min(), points*.getAt(0).max(), points*.getAt(1).max()] as int[]
}

byte[] glyphData(List contours) {
    if (!contours) return new byte[0]
    def data = bytes { DataOutputStream out ->
        out.writeShort(contours.size())
        boundsOf(contours).each { out.writeShort(it) }
        int end = -1
        contours.each { end += it.size(); out.writeShort(end) }
        out.writeShort(0)
        def points = contours.collectMany { it }
        points.each { out.writeByte(it[2] ? 1 : 0) }
        [0, 1].each { axis ->
            int previous = 0
            points.each { out.writeShort(it[axis] - previous); previous = it[axis] }
        }
    }
    Arrays.copyOf(data, (data.length + 3).intdiv(4) * 4)
}

// glyphs: list of [codePoint, contours, advance], sorted by code point.
byte[] buildFont(List glyphs) {
    def all = [[codePoint: null, contours: [], advance: EM]] + glyphs
    def data = all.collect { glyphData(it.contours) }
    def boxes = all.collect { boundsOf(it.contours) }
    def drawn = (0..<all.size()).findAll { all[it].contours }
    int xMin = drawn.collect { boxes[it][0] }.min() ?: 0
    int yMin = drawn.collect { boxes[it][1] }.min() ?: 0
    int xMax = drawn.collect { boxes[it][2] }.max() ?: 0
    int yMax = drawn.collect { boxes[it][3] }.max() ?: 0
    int maxPoints = all.collect { it.contours.collect { c -> c.size() }.sum() ?: 0 }.max() as int
    int maxContours = all.collect { it.contours.size() }.max() as int

    def tables = new TreeMap<String, byte[]>()
    tables.glyf = bytes { out -> data.each { out.write(it) } }
    tables.loca = bytes { out ->
        int offset = 0
        out.writeInt(0)
        data.each { offset += it.length; out.writeInt(offset) }
    }
    tables.head = bytes { out ->
        [0x00010000, 0x00010000, 0, 0x5F0F3CF5].each { out.writeInt(it) }
        out.writeShort(0x000B)
        out.writeShort(EM)
        out.writeLong(0)
        out.writeLong(0)
        [xMin, yMin, xMax, yMax, 0, 8, 2, 1, 0].each { out.writeShort(it) }
    }
    tables.hhea = bytes { out ->
        out.writeInt(0x00010000)
        int minRight = drawn.collect { all[it].advance - boxes[it][2] }.min() ?: 0
        [EM, 0, 0, all*.advance.max(), xMin, minRight, xMax, 1, 0, 0, 0, 0, 0, 0, 0, all.size()].each { out.writeShort(it as int) }
    }
    tables.maxp = bytes { out ->
        out.writeInt(0x00010000)
        [all.size(), maxPoints, maxContours, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0].each { out.writeShort(it) }
    }
    tables.hmtx = bytes { out ->
        all.eachWithIndex { glyph, i ->
            out.writeShort(glyph.advance)
            out.writeShort(boxes[i][0])
        }
    }
    tables.cmap = bytes { out ->
        def mapped = (1..<all.size()).collect { [all[it].codePoint as int, it] }
        def segments = mapped.collect { [it[0], it[0], (it[1] - it[0]) & 0xFFFF] } + [[0xFFFF, 0xFFFF, 1]]
        int count = segments.size()
        int selector = 31 - Integer.numberOfLeadingZeros(count)
        int range = 2 << selector
        [0, 1, 3, 1].each { out.writeShort(it) }
        out.writeInt(12)
        [4, 16 + count * 8, 0, count * 2, range, selector, count * 2 - range].each { out.writeShort(it) }
        segments.each { out.writeShort(it[1]) }
        out.writeShort(0)
        segments.each { out.writeShort(it[0]) }
        segments.each { out.writeShort(it[2]) }
        segments.each { out.writeShort(0) }
    }
    tables.name = bytes { out ->
        def names = [1: 'Shindo Icons', 2: 'Regular', 3: 'ShindoIcons-Regular', 4: 'Shindo Icons', 5: 'Version 1.0', 6: 'ShindoIcons-Regular']
        out.writeShort(0)
        out.writeShort(names.size())
        out.writeShort(6 + names.size() * 12)
        int offset = 0
        names.each { id, value ->
            int size = value.length() * 2
            [3, 1, 0x409, id, size, offset].each { out.writeShort(it as int) }
            offset += size
        }
        names.values().each { out.write(it.getBytes('UTF-16BE')) }
    }
    tables.post = bytes { out ->
        out.writeInt(0x00030000)
        [0, 0, 0, 0, 0, 0, 0].each { out.writeInt(it) }
    }
    tables['OS/2'] = bytes { out ->
        int first = glyphs ? glyphs.first().codePoint : 0
        int last = glyphs ? glyphs.last().codePoint : 0
        [4, EM, 400, 5, 0, 650, 600, 0, 75, 650, 600, 0, 350, 50, 250, 0].each { out.writeShort(it) }
        out.write(new byte[10])
        [0, 0x10000000, 0, 0].each { out.writeInt(it) }
        out.writeBytes('SHND')
        [0x40, first, last, EM, 0, 0, EM, 0].each { out.writeShort(it) }
        out.writeInt(1)
        out.writeInt(0)
        [500, 700, 0, 0x20, 0].each { out.writeShort(it) }
    }

    int count = tables.size()
    int selector = 31 - Integer.numberOfLeadingZeros(count)
    int range = 16 << selector
    int headOffset = 0
    byte[] font = bytes { out ->
        out.writeInt(0x00010000)
        [count, range, selector, count * 16 - range].each { out.writeShort(it) }
        int offset = 12 + count * 16
        tables.each { tag, table ->
            if (tag == 'head') headOffset = offset
            out.writeBytes(tag)
            out.writeInt((int) checksum(table))
            out.writeInt(offset)
            out.writeInt(table.length)
            offset += (table.length + 3).intdiv(4) * 4
        }
        tables.values().each { table ->
            out.write(table)
            out.write(new byte[(4 - table.length % 4) % 4])
        }
    }
    int adjustment = (int) ((0xB1B0AFBAL - checksum(font)) & 0xFFFFFFFFL)
    for (int i = 0; i < 4; i++) font[headOffset + 8 + i] = (byte) (adjustment >>> (24 - 8 * i))
    font
}

// ---------------------------------------------------------------- Project

def flags = args as Set
def unknown = flags - ['--check', '--extract', '--force']
if (unknown) fail("Unexpected argument: ${unknown.join(' ')}")

def projectDir = new File('.').canonicalFile
if (!new File(projectDir, 'src/main').isDirectory()) fail('Run this script from the module root (src/main not found).')

def kotlinPackage = 'com.shindoclient.management.nanovg.font'
def assets = new File(projectDir, 'src/main/resources/assets/minecraft/shindo')
def ttfFile = new File(assets, 'fonts/Icons.ttf')
def lucideFile = new File(assets, 'fonts/lucide/codepoints.json')
def kotlinFile = new File(projectDir, "src/main/kotlin/${kotlinPackage.replace('.', '/')}/Icons.kt")
def svgDir = new File(projectDir, 'scripts/icons/svg')
def registryFile = new File(projectDir, 'scripts/icons/codepoints.json')

def constantName = { String name -> name.split('-').collect { it.capitalize() }.join('') }
def hex = { int codePoint -> String.format('%04X', codePoint) }

if (flags.contains('--extract')) {
    if (!ttfFile.exists()) fail("Font not found: ${ttfFile}")
    def names = [:]
    if (kotlinFile.exists()) {
        (kotlinFile.getText('UTF-8') =~ /val (\w+)\s*:\s*String\s*=\s*"\\u([0-9a-fA-F]{4})"/).each {
            names[Integer.parseInt(it[2], 16)] = it[1].replaceAll(/(?<=[a-z0-9])(?=[A-Z])/, '-').toLowerCase()
        }
    }
    def categories = [shindo: 'brand', discord: 'brand', spotify: 'brand']
    def header = ByteBuffer.wrap(ttfFile.bytes)
    def tableOffset = { String tag ->
        for (int i = 0; i < header.getShort(4); i++) {
            byte[] raw = new byte[4]
            for (int k = 0; k < 4; k++) raw[k] = header.get(12 + i * 16 + k)
            if (new String(raw, 'US-ASCII') == tag) return header.getInt(12 + i * 16 + 8)
        }
        fail("Table ${tag} not found")
    }
    int unitsPerEm = header.getShort(tableOffset('head') + 18)
    int hhea = tableOffset('hhea')
    double lineHeight = header.getShort(hhea + 4) - header.getShort(hhea + 6)

    def font = Font.createFont(Font.TRUETYPE_FONT, ttfFile).deriveFont(unitsPerEm as float)
    def context = new FontRenderContext(null, true, true)
    def num = { double v -> BigDecimal.valueOf(v).setScale(2, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().toPlainString() }
    for (int codePoint = 0xE000; codePoint <= PUA_END; codePoint++) {
        if (!font.canDisplay(codePoint)) continue
        def outline = font.createGlyphVector(context, Character.toChars(codePoint)).outline
        def area = new Area(outline)
        if (area.isEmpty()) continue
        double[] b = tightBounds(area)
        double side = Math.max(b[2] - b[0], b[3] - b[1])

        def d = new StringBuilder()
        double[] c = new double[6]
        for (def it = outline.getPathIterator(null); !it.isDone(); it.next()) {
            int type = it.currentSegment(c)
            d << ['M', 'L', 'Q', 'C', 'Z'][type]
            d << (0..<[2, 2, 4, 6, 0][type]).collect { num(c[it]) }.join(' ')
        }

        String name = names[codePoint] ?: "glyph-${hex(codePoint).toLowerCase()}"
        def target = new File(svgDir, "${categories[name] ?: 'misc'}/${name}.svg")
        if (target.exists() && !flags.contains('--force')) {
            println "Skipped ${name}: ${target.name} already exists"
            continue
        }
        target.parentFile.mkdirs()
        def viewBox = [(b[0] + b[2] - side) / 2, (b[1] + b[3] - side) / 2, side, side].collect { num(it as double) }.join(' ')
        def size = num(Math.min(1d, side / lineHeight))
        target.setText("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"${viewBox}\" data-size=\"${size}\">\n  <path d=\"${d}\"/>\n</svg>\n", 'UTF-8')
        println "Extracted ${name} (U+${hex(codePoint)})"
    }
    return
}

if (!svgDir.isDirectory()) fail("SVG folder not found: ${svgDir}")

def icons = []
svgDir.eachFileRecurse { File file ->
    if (!file.isFile() || !file.name.toLowerCase().endsWith('.svg')) return
    def relative = svgDir.toPath().relativize(file.toPath()).toString().replace(File.separator, '/')
    def parts = relative.tokenize('/')
    def name = parts.last()[0..-5]
    if (parts.size() > 2) fail("Only one folder level is allowed: ${relative}")
    if (!(name ==~ /[a-z][a-z0-9]*(-[a-z0-9]+)*/)) fail("Invalid icon name (use kebab-case): ${relative}")
    icons << [name: name, category: parts.size() == 2 ? parts[0] : 'misc', file: file]
}
if (!icons) fail("No SVG files in ${svgDir}")
icons.sort { a, b -> a.category <=> b.category ?: a.name <=> b.name }
icons.groupBy { constantName(it.name) }.each { constant, list ->
    if (list.size() > 1) fail("Two icons map to Icons.${constant}: ${list*.file*.name.join(', ')}")
}

def registry = new LinkedHashMap()
if (registryFile.exists()) registry.putAll(new JsonSlurper().parse(registryFile, 'UTF-8') as Map)

icons*.category.unique(false).each { category ->
    if (registry.containsKey(category)) return
    int start = registry ? registry.values().collect { Integer.parseInt(it.start, 16) }.max() + BLOCK : PUA_START
    registry[category] = [start: hex(start), icons: [:]]
}

def used = [:]
registry.each { category, block ->
    block.icons.each { name, value ->
        int codePoint = Integer.parseInt(value, 16)
        if (codePoint < 0xE000 || codePoint > PUA_END) fail("U+${value} (${category}/${name}) is outside the private use area")
        if (used.containsKey(codePoint)) fail("U+${value} is assigned to both ${used[codePoint]} and ${category}/${name}")
        used[codePoint] = "${category}/${name}"
    }
}
def reserved = lucideFile.exists() ? (new JsonSlurper().parse(lucideFile, 'UTF-8') as Map).values().collect { it as int } as Set : [] as Set
used.each { codePoint, owner ->
    if (reserved.contains(codePoint)) fail("U+${hex(codePoint)} (${owner}) collides with a Lucide icon, which would hide it")
}

def added = []
icons.each { icon ->
    def block = registry[icon.category]
    if (!block.icons.containsKey(icon.name)) {
        int codePoint = Integer.parseInt(block.start, 16)
        while (used.containsKey(codePoint) || reserved.contains(codePoint)) codePoint++
        if (codePoint > PUA_END) fail("No free code point left for ${icon.category}/${icon.name}")
        block.icons[icon.name] = hex(codePoint)
        used[codePoint] = "${icon.category}/${icon.name}"
        added << "${icon.category}/${icon.name} U+${hex(codePoint)}"
    }
    icon.codePoint = Integer.parseInt(block.icons[icon.name], 16)
}

def glyphs = icons.collect { icon ->
    try {
        [codePoint: icon.codePoint, contours: contoursOf(readIcon(icon.file)), advance: EM]
    } catch (Exception e) {
        fail("${icon.category}/${icon.name}.svg: ${e.message}")
    }
}.sort { it.codePoint }

byte[] ttf = buildFont(glyphs)

def kotlin = new StringBuilder()
kotlin << "package ${kotlinPackage}\n\n"
kotlin << "@Suppress(\"unused\")\n"
kotlin << "object Icons {\n"
kotlin << icons.groupBy { it.category }.values().collect { group ->
    group.sort(false) { it.codePoint }.collect {
        "\tconst val ${constantName(it.name)}: String = \"\\u${hex(it.codePoint).toLowerCase()}\"\n"
    }.join('')
}.join('\n')
kotlin << "}\n"

def sorted = new LinkedHashMap()
registry.entrySet().sort { it.value.start }.each { entry ->
    sorted[entry.key] = [start: entry.value.start, icons: entry.value.icons.entrySet().sort { it.value }.collectEntries { [(it.key): it.value] }]
}
def json = JsonOutput.prettyPrint(JsonOutput.toJson(sorted)) + '\n'

def outputs = [(ttfFile): ttf, (kotlinFile): kotlin.toString().getBytes('UTF-8'), (registryFile): json.getBytes('UTF-8')]
def outdated = outputs.findAll { file, content -> !file.exists() || !Arrays.equals(file.bytes, content) }.keySet()

if (flags.contains('--check')) {
    if (outdated) fail("Outdated: ${outdated*.name.join(', ')}. Run groovy scripts/generate_icons.groovy")
    println 'Icon font is up to date.'
    return
}

outdated.each { file ->
    file.parentFile.mkdirs()
    file.bytes = outputs[file]
}

println "${icons.size()} icons, ${outdated.size()} files updated"
if (added) println "New: ${added.join(', ')}"
def missing = used.values() - icons.collect { "${it.category}/${it.name}".toString() }
if (missing) println "Reserved without SVG (not in the font): ${missing.collect { it.toString() }.join(', ')}"
