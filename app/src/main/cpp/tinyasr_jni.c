#define _GNU_SOURCE
#include <jni.h>
#include <sched.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "tinyasr.h"
#include "tinylid.h"

static char g_last_err[512] = "";

static void set_err(const char *msg) {
    if (!msg) {
        g_last_err[0] = '\0';
        return;
    }
    snprintf(g_last_err, sizeof(g_last_err), "%s", msg);
}

static int pin_to_big_cores(void) {
    int cap[CPU_SETSIZE];
    int n = 0, max = 0, big = 0;
    for (; n < CPU_SETSIZE; n++) {
        char path[64];
        snprintf(path, sizeof(path), "/sys/devices/system/cpu/cpu%d/cpu_capacity", n);
        FILE *f = fopen(path, "r");
        if (f == NULL) break;
        if (fscanf(f, "%d", &cap[n]) != 1) cap[n] = 0;
        fclose(f);
        if (cap[n] > max) max = cap[n];
    }
    cpu_set_t set;
    CPU_ZERO(&set);
    for (int i = 0; i < n; i++) {
        if (max > 0 && cap[i] * 10 >= max * 9) {
            CPU_SET(i, &set);
            big++;
        }
    }
    if (big > 0) sched_setaffinity(0, sizeof(set), &set);
    return big;
}

JNIEXPORT jstring JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeGetLastError(JNIEnv *env, jobject thiz) {
    (void)thiz;
    return (*env)->NewStringUTF(env, g_last_err);
}

JNIEXPORT jlong JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeLoad(
        JNIEnv *env, jobject thiz, jstring asr_path, jstring vad_path) {
    (void)thiz;
    set_err("");
    if (!asr_path || !vad_path) {
        set_err("Missing model path");
        return 0;
    }
    const char *c_asr = (*env)->GetStringUTFChars(env, asr_path, NULL);
    const char *c_vad = (*env)->GetStringUTFChars(env, vad_path, NULL);
    char err[512] = "";
    tinyasr_models *m = tinyasr_load_file(c_asr, c_vad, err, sizeof(err));
    (*env)->ReleaseStringUTFChars(env, asr_path, c_asr);
    (*env)->ReleaseStringUTFChars(env, vad_path, c_vad);
    if (!m) {
        set_err(err[0] ? err : "tinyasr_load_file failed");
        return 0;
    }
    int big = pin_to_big_cores();
    tinyasr_set_threads(m, big > 0 ? (uint32_t)big : 2u);
    return (jlong)(intptr_t)m;
}

JNIEXPORT void JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeFree(JNIEnv *env, jobject thiz, jlong handle) {
    (void)env;
    (void)thiz;
    tinyasr_models *m = (tinyasr_models *)(intptr_t)handle;
    if (m) tinyasr_free(m);
}

JNIEXPORT jlong JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeSessionNew(
        JNIEnv *env, jobject thiz, jlong model_handle, jstring lang) {
    (void)thiz;
    set_err("");
    tinyasr_models *m = (tinyasr_models *)(intptr_t)model_handle;
    if (!m) {
        set_err("Model not loaded");
        return 0;
    }
    const char *c_lang = lang ? (*env)->GetStringUTFChars(env, lang, NULL) : "en";
    char err[512] = "";
    tinyasr_session *s = tinyasr_session_new(m, c_lang, NULL, 4u, 0, err, sizeof(err));
    if (lang) (*env)->ReleaseStringUTFChars(env, lang, c_lang);
    if (!s) {
        set_err(err[0] ? err : "tinyasr_session_new failed");
        return 0;
    }
    return (jlong)(intptr_t)s;
}

JNIEXPORT jstring JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeSessionPush(
        JNIEnv *env, jobject thiz, jlong session_handle, jfloatArray pcm) {
    (void)thiz;
    tinyasr_session *s = (tinyasr_session *)(intptr_t)session_handle;
    if (!s || !pcm) return (*env)->NewStringUTF(env, "[]");
    jsize len = (*env)->GetArrayLength(env, pcm);
    if (len <= 0) return (*env)->NewStringUTF(env, "[]");
    jfloat *buf = (*env)->GetFloatArrayElements(env, pcm, NULL);
    if (!buf) return (*env)->NewStringUTF(env, "[]");
    const char *res = tinyasr_session_push(s, buf, (size_t)len);
    (*env)->ReleaseFloatArrayElements(env, pcm, buf, JNI_ABORT);
    return (*env)->NewStringUTF(env, res ? res : "[]");
}

JNIEXPORT jstring JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeSessionFinish(
        JNIEnv *env, jobject thiz, jlong session_handle) {
    (void)thiz;
    tinyasr_session *s = (tinyasr_session *)(intptr_t)session_handle;
    if (!s) return (*env)->NewStringUTF(env, "[]");
    const char *res = tinyasr_session_finish(s);
    return (*env)->NewStringUTF(env, res ? res : "[]");
}

JNIEXPORT void JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeSessionFree(
        JNIEnv *env, jobject thiz, jlong session_handle) {
    (void)env;
    (void)thiz;
    tinyasr_session *s = (tinyasr_session *)(intptr_t)session_handle;
    if (s) tinyasr_session_free(s);
}

JNIEXPORT jlong JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeFileNew(
        JNIEnv *env, jobject thiz, jlong model_handle, jstring lang) {
    (void)thiz;
    set_err("");
    tinyasr_models *m = (tinyasr_models *)(intptr_t)model_handle;
    if (!m) {
        set_err("Model not loaded");
        return 0;
    }
    const char *c_lang = lang ? (*env)->GetStringUTFChars(env, lang, NULL) : "en";
    char err[512] = "";
    tinyasr_file *f = tinyasr_file_new(m, c_lang, 4u, err, sizeof(err));
    if (lang) (*env)->ReleaseStringUTFChars(env, lang, c_lang);
    if (!f) {
        set_err(err[0] ? err : "tinyasr_file_new failed");
        return 0;
    }
    return (jlong)(intptr_t)f;
}

JNIEXPORT void JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeFilePush(
        JNIEnv *env, jobject thiz, jlong file_handle, jfloatArray pcm) {
    (void)thiz;
    tinyasr_file *f = (tinyasr_file *)(intptr_t)file_handle;
    if (!f || !pcm) return;
    jsize len = (*env)->GetArrayLength(env, pcm);
    if (len <= 0) return;
    jfloat *buf = (*env)->GetFloatArrayElements(env, pcm, NULL);
    if (!buf) return;
    tinyasr_file_push(f, buf, (size_t)len);
    (*env)->ReleaseFloatArrayElements(env, pcm, buf, JNI_ABORT);
}

JNIEXPORT void JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeFileFinish(
        JNIEnv *env, jobject thiz, jlong file_handle) {
    (void)env;
    (void)thiz;
    tinyasr_file *f = (tinyasr_file *)(intptr_t)file_handle;
    if (f) tinyasr_file_finish(f);
}

JNIEXPORT jstring JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeFileNext(
        JNIEnv *env, jobject thiz, jlong file_handle) {
    (void)thiz;
    tinyasr_file *f = (tinyasr_file *)(intptr_t)file_handle;
    if (!f) return NULL;
    const char *res = tinyasr_file_next(f);
    if (!res) return NULL;
    return (*env)->NewStringUTF(env, res);
}

JNIEXPORT void JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeFileFree(
        JNIEnv *env, jobject thiz, jlong file_handle) {
    (void)env;
    (void)thiz;
    tinyasr_file *f = (tinyasr_file *)(intptr_t)file_handle;
    if (f) tinyasr_file_free(f);
}

static unsigned char *read_all_bytes(const char *path, size_t *out_len) {
    if (out_len) *out_len = 0;
    if (!path) return NULL;
    FILE *f = fopen(path, "rb");
    if (!f) return NULL;
    fseek(f, 0, SEEK_END);
    long sz = ftell(f);
    if (sz <= 0) {
        fclose(f);
        return NULL;
    }
    rewind(f);
    unsigned char *buf = (unsigned char *)malloc((size_t)sz);
    if (!buf) {
        fclose(f);
        return NULL;
    }
    size_t got = fread(buf, 1, (size_t)sz, f);
    fclose(f);
    if (got != (size_t)sz) {
        free(buf);
        return NULL;
    }
    if (out_len) *out_len = got;
    return buf;
}

JNIEXPORT jlong JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeLidLoad(
        JNIEnv *env, jobject thiz, jstring lid_path, jstring vad_path) {
    (void)thiz;
    if (!lid_path) return 0;
    const char *c_lid = (*env)->GetStringUTFChars(env, lid_path, NULL);
    size_t lid_len = 0;
    unsigned char *lid_bytes = read_all_bytes(c_lid, &lid_len);
    (*env)->ReleaseStringUTFChars(env, lid_path, c_lid);
    if (!lid_bytes || lid_len == 0) {
        if (lid_bytes) free(lid_bytes);
        return 0;
    }
    TinylidModel *lid = tinylid_load(lid_bytes, lid_len);
    free(lid_bytes);
    if (!lid) return 0;

    if (vad_path) {
        const char *c_vad = (*env)->GetStringUTFChars(env, vad_path, NULL);
        size_t vad_len = 0;
        unsigned char *vad_bytes = read_all_bytes(c_vad, &vad_len);
        (*env)->ReleaseStringUTFChars(env, vad_path, c_vad);
        if (vad_bytes && vad_len > 0) {
            tinylid_set_vad(lid, vad_bytes, vad_len);
        }
        if (vad_bytes) free(vad_bytes);
    }
    return (jlong)(intptr_t)lid;
}

JNIEXPORT jstring JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeLidDetect(
        JNIEnv *env, jobject thiz, jlong lid_handle, jfloatArray pcm, jstring candidates) {
    (void)thiz;
    TinylidModel *lid = (TinylidModel *)(intptr_t)lid_handle;
    if (!lid || !pcm) return (*env)->NewStringUTF(env, "");
    jsize len = (*env)->GetArrayLength(env, pcm);
    if (len <= 0) return (*env)->NewStringUTF(env, "");
    jfloat *buf = (*env)->GetFloatArrayElements(env, pcm, NULL);
    if (!buf) return (*env)->NewStringUTF(env, "");
    const char *c_cand = candidates ? (*env)->GetStringUTFChars(env, candidates, NULL) : "en,ru,uz-Latn";
    char lang[32] = "";
    float prob = 0.0f;
    int rc = tinylid_detect(lid, buf, (size_t)len, c_cand, lang, sizeof(lang), &prob);
    if (candidates) (*env)->ReleaseStringUTFChars(env, candidates, c_cand);
    (*env)->ReleaseFloatArrayElements(env, pcm, buf, JNI_ABORT);
    if (rc != 1 || lang[0] == ' ') return (*env)->NewStringUTF(env, "");
    char out[64];
    snprintf(out, sizeof(out), "%s|%.4f", lang, prob);
    return (*env)->NewStringUTF(env, out);
}

JNIEXPORT void JNICALL
Java_online_uzarticle_edu_data_TinyAsrEngine_nativeLidFree(
        JNIEnv *env, jobject thiz, jlong lid_handle) {
    (void)env;
    (void)thiz;
    TinylidModel *lid = (TinylidModel *)(intptr_t)lid_handle;
    if (lid) tinylid_free(lid);
}
