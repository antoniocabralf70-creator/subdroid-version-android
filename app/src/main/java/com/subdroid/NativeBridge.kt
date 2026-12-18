
package com.subdroid

object NativeBridge {

    init {
        System.loadLibrary("subdroid_native")
    }

    external fun getNativeInfo(): String
}
