
#include <jni.h>
#include <string>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_subdroid_NativeBridge_getNativeInfo(
    JNIEnv* env,
    jobject
) {
    std::string info =
        "SubDroid Native Engine\n"
        "Architecture: ARM64\n"
        "Status: Native library loaded\n"
        "Wine: Not integrated\n"
        "Box64: Not integrated";

    return env->NewStringUTF(info.c_str());
}
