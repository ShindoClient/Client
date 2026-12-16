package com.shindoclient.management.addon.loader

import com.shindoclient.addon.api.ShindoAddon
import java.net.URLClassLoader

class LoadedAddon(val manifest: AddonManifest, val addon: ShindoAddon, val classLoader: URLClassLoader)
