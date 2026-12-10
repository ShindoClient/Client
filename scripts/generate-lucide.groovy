#!/usr/bin/env groovy
// Installs or updates the Lucide icon font and generates the Kotlin mapping (Lucide.kt).
//
// Source: the "lucide-font-<version>.zip" asset of the GitHub releases (https://github.com/lucide-icons/lucide/releases),
// which ships lucide.ttf, codepoints.json (icon name -> code point) and info.json (icons present in the font).
//
// Usage (from the module root, only needs Groovy):
//   groovy scripts/generate-lucide.groovy                      # update to the latest release, if there is a new one
//   groovy scripts/generate-lucide.groovy --check              # only report whether a new release exists
//   groovy scripts/generate-lucide.groovy --force              # regenerate even if already up to date
//   groovy scripts/generate-lucide.groovy --version 1.87.0     # a specific release
//   groovy scripts/generate-lucide.groovy --zip path/to.zip --version 1.87.0   # an already downloaded font zip
//   groovy scripts/generate-lucide.groovy --package com.acme.client.lucide     # override the Kotlin package
//
// Files written:
//   src/main/resources/assets/minecraft/shindo/fonts/lucide/Lucide.ttf
//   src/main/resources/assets/minecraft/shindo/fonts/lucide/codepoints.json   (only the names that exist in the font)
//   src/main/resources/assets/minecraft/shindo/licenses/lucide.txt            (ISC + MIT notices, must ship with the font)
//   src/main/kotlin/<package>/Lucide.kt                                       (one typed constant per icon)

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import java.nio.file.Files
import java.util.zip.ZipFile

def REPOSITORY = 'https://github.com/lucide-icons/lucide'
def RAW = 'https://raw.githubusercontent.com/lucide-icons/lucide'

def fail = { String message ->
    System.err.println(message)
    System.exit(1)
}

def options = [:]
def flags = [] as Set
for (int i = 0; i < args.length; i++) {
    if (args[i] in ['--check', '--force']) {
        flags << args[i]
    } else if (args[i] in ['--version', '--zip', '--package'] && i + 1 < args.length) {
        def key = args[i]
        options[key] = args[++i]
    } else {
        fail("Unexpected argument: ${args[i]}")
    }
}

def projectDir = new File('.').canonicalFile
if (!new File(projectDir, 'src/main').isDirectory()) fail('Run this script from the module root (src/main not found).')
if (options['--zip'] && !options['--version']) fail('--zip also needs --version.')

def kotlinPackage = options['--package'] ?: 'com.shindoclient.management.nanovg.font.lucide'
def assets = new File(projectDir, 'src/main/resources/assets/minecraft/shindo')
def ttfFile = new File(assets, 'fonts/lucide/Lucide.ttf')
def codePointsFile = new File(assets, 'fonts/lucide/codepoints.json')
def licenseFile = new File(assets, 'licenses/lucide.txt')
def kotlinFile = new File(projectDir, "src/main/kotlin/${kotlinPackage.replace('.', '/')}/Lucide.kt")

def open = { String url, boolean followRedirects ->
    HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection()
    connection.instanceFollowRedirects = followRedirects
    connection.connectTimeout = 15000
    connection.readTimeout = 60000
    connection.setRequestProperty('User-Agent', 'generate-lucide')
    connection
}

// "releases/latest" redirects to "releases/tag/<version>", which avoids the rate limited GitHub API.
def latestVersion = {
    def connection = open("${REPOSITORY}/releases/latest", false)
    def status = connection.responseCode
    def location = connection.getHeaderField('Location')
    def match = location =~ '/releases/tag/v?([0-9][^/?#]*)$'
    if (!match.find()) fail("Could not find the latest release (HTTP ${status}, Location: ${location}).")
    match.group(1)
}

def download = { String url, File target ->
    def connection = open(url, true)
    if (connection.responseCode != 200) throw new IOException("HTTP ${connection.responseCode} for ${url}")
    connection.inputStream.withStream { input -> target.withOutputStream { it << input } }
    target
}

def installedText = kotlinFile.exists() ? kotlinFile.getText('UTF-8') : ''
def installedMatch = installedText =~ /const val VERSION = "([^"]+)"/
def installed = installedMatch.find() ? installedMatch.group(1) : null

def version = options['--version'] ?: latestVersion()
def complete = [ttfFile, codePointsFile, licenseFile, kotlinFile].every { it.exists() }
def legacyFormat = installedText.contains('LucideGlyph(') // constants used to be LucideGlyph values, now they are strings
def upToDate = installed == version && complete && !legacyFormat

if (flags.contains('--check')) {
    println(upToDate ? "Lucide ${version} is up to date." : "Lucide update available: ${installed ?: 'not installed'} -> ${version}")
    return
}
if (upToDate && !flags.contains('--force')) {
    println "Lucide ${version} is already installed. Use --force to regenerate."
    return
}

def temp = Files.createTempDirectory('lucide-font').toFile()
temp.deleteOnExit()

File zip
if (options['--zip']) {
    zip = new File(options['--zip']).canonicalFile
    if (!zip.exists()) fail("Zip not found: ${zip}")
} else {
    println "Downloading Lucide ${version}..."
    try {
        zip = download("${REPOSITORY}/releases/download/${version}/lucide-font-${version}.zip", new File(temp, 'lucide-font.zip'))
    } catch (IOException e) {
        fail("Download failed: ${e.message}\nA brand new release may not have its assets uploaded yet.")
    }
}

// Entries are matched by file name and written to fixed targets, so paths inside the zip are never trusted.
def extracted = [:]
new ZipFile(zip).withCloseable { archive ->
    ['lucide.ttf', 'codepoints.json', 'info.json'].each { name ->
        def entry = archive.entries().toList().find { !it.directory && it.name.tokenize('/').last() == name }
        if (entry == null) throw new IllegalStateException("Missing ${name} in ${zip.name}")
        def target = new File(temp, name)
        archive.getInputStream(entry).withStream { input -> target.withOutputStream { it << input } }
        extracted[name] = target
    }
}

def license = new File(temp, 'LICENSE')
try {
    download("${RAW}/${version}/LICENSE", license)
} catch (IOException e) {
    if (!licenseFile.exists()) fail("Could not download the license: ${e.message}")
    println "Warning: could not download the license, keeping the current one (${e.message})."
    license = null
}

def json = new JsonSlurper()
def allCodePoints = json.parse(extracted['codepoints.json'], 'UTF-8') as Map
def inFont = (json.parse(extracted['info.json'], 'UTF-8') as Map).keySet()
def codePoints = new TreeMap<String, Integer>()
inFont.each { String name ->
    if (!allCodePoints.containsKey(name)) throw new IllegalStateException("info.json lists '${name}' but codepoints.json does not")
    codePoints[name] = allCodePoints[name] as Integer
}

def pascal = { String name -> name.split('-').collect { it.capitalize() }.join('') }
def constants = new TreeMap<String, Integer>()
codePoints.each { name, codePoint ->
    def constant = pascal(name)
    if (!(constant ==~ /[A-Za-z][A-Za-z0-9]*/)) throw new IllegalStateException("'${name}' is not a valid Kotlin name")
    if (constants.containsKey(constant) && constants[constant] != codePoint) {
        throw new IllegalStateException("'${name}' and another icon map to ${constant} with different glyphs")
    }
    constants[constant] = codePoint
}

def kotlin = new StringBuilder()
kotlin << "package ${kotlinPackage}\n\n"
kotlin << "@Suppress(\"unused\")\n"
kotlin << "object Lucide {\n"
kotlin << "    const val VERSION = \"${version}\"\n\n"
constants.each { constant, codePoint ->
    kotlin << "    const val ${constant}: String = \"${String.format('\\u%04X', codePoint)}\"\n"
}
kotlin << "}\n"

def previous = (installedText =~ /val (\w+)\b/).collect { it[1] }.findAll { it != 'VERSION' } as Set

// Everything is downloaded and validated at this point, only now the project is touched.
[ttfFile, codePointsFile, licenseFile, kotlinFile].each { it.parentFile.mkdirs() }
ttfFile.bytes = extracted['lucide.ttf'].bytes
codePointsFile.setText(JsonOutput.toJson(codePoints) + '\n', 'UTF-8')
if (license != null) licenseFile.bytes = license.bytes
kotlinFile.setText(kotlin.toString(), 'UTF-8')

println "Lucide ${installed ?: '(none)'} -> ${version}: ${constants.size()} constants, ${codePoints.size()} names"
if (previous) {
    def added = constants.keySet().findAll { !previous.contains(it) }
    def removed = previous.findAll { !constants.containsKey(it) }.sort()
    println "Added ${added.size()}${added ? ': ' + added.join(', ') : ''}"
    println "Removed ${removed.size()}${removed ? ' (references to these will no longer compile): ' + removed.join(', ') : ''}"
}
