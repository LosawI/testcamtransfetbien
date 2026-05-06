#include <cstdlib>
#include <linux/time.h>
#include <unistd.h>
#include "utilbase.h"
#include "UVCStatusCallback.h"
#include "libuvc_internal.h"

#define  LOCAL_DEBUG 0

UVCStatusCallback::UVCStatusCallback(uvc_device_handle_t *devh)
		:   mDeviceHandle(devh),
			mStatusCallbackObj(nullptr) {

	ENTER();
	pthread_mutex_init(&status_mutex, nullptr);

	uvc_set_status_callback(mDeviceHandle, uvc_status_callback, (void *)this);
	EXIT();
}

UVCStatusCallback::~UVCStatusCallback() {

	ENTER();
	pthread_mutex_destroy(&status_mutex);
	EXIT();
}

int UVCStatusCallback::setCallback(JNIEnv *env, jobject status_callback_obj) {

	ENTER();
	pthread_mutex_lock(&status_mutex);
	{
		if (!env->IsSameObject(mStatusCallbackObj, status_callback_obj)) {
			istatuscallback_fields.onStatus = nullptr;
			if (mStatusCallbackObj) {
				env->DeleteGlobalRef(mStatusCallbackObj);
			}
			mStatusCallbackObj = status_callback_obj;
			if (status_callback_obj) {
				// get method IDs of Java object for callback
				jclass clazz = env->GetObjectClass(status_callback_obj);
				if (LIKELY(clazz)) {
					istatuscallback_fields.onStatus = env->GetMethodID(clazz,
																	   "onStatus",    "(IIIILjava/nio/ByteBuffer;)V");
				} else {
					LOGW("failed to get object class");
				}
				env->ExceptionClear();
				if (!istatuscallback_fields.onStatus) {
					LOGE("Can't find IStatusCallback#onStatus");
					env->DeleteGlobalRef(status_callback_obj);
					mStatusCallbackObj = status_callback_obj = nullptr;
				}
			}
		}
	}
	pthread_mutex_unlock(&status_mutex);
	RETURN(0, int);
}

void UVCStatusCallback::notifyStatusCallback(JNIEnv* env, uvc_status_class status_class, int event, int selector, uvc_status_attribute status_attribute, void *data, size_t data_len) {

	pthread_mutex_lock(&status_mutex);
	{
		if (mStatusCallbackObj) {
			jobject buf = env->NewDirectByteBuffer(data, data_len);
			env->CallVoidMethod(mStatusCallbackObj, istatuscallback_fields.onStatus, (int)status_class, event, selector, (int)status_attribute, buf);
			env->ExceptionClear();
			env->DeleteLocalRef(buf);
		}
	}
	pthread_mutex_unlock(&status_mutex);
}

// ====================================================================
// PATCH ANTI-CRASH (SIGABRT)
// Modification gestion VM Java pour l'application
// ====================================================================
void UVCStatusCallback::uvc_status_callback(uvc_status_class status_class, int event, int selector, uvc_status_attribute status_attribute, void *data, size_t data_len, void *user_ptr) {

	UVCStatusCallback *statusCallback = reinterpret_cast<UVCStatusCallback *>(user_ptr);
	if (!statusCallback) return;

	JavaVM *vm = getVM();
	if (!vm) return;

	JNIEnv *env = nullptr;
	bool needsDetach = false; // Le flag qui va vérifier si on peut détacher

	// 1. On vérifie poliment si on est déjà attaché au thread Java
	int getEnvStat = vm->GetEnv(reinterpret_cast<void **>(&env), JNI_VERSION_1_6);

	if (getEnvStat == JNI_EDETACHED) {
		// Le thread n'est pas attaché (c'est un thread C++ pur de l'USB)
		// On doit l'attacher à la VM
		if (vm->AttachCurrentThread(&env, nullptr) != 0) {
			LOGE("Failed to attach current thread");
			return;
		}
		needsDetach = true; // On a attaché nous-mêmes, on devra détacher
	} else if (getEnvStat == JNI_EVERSION) {
		LOGE("GetEnv: version not supported");
		return;
	}

	// On envoie les données
	statusCallback->notifyStatusCallback(env, status_class, event, selector, status_attribute, data, data_len);

	// on ne détache QUE si on avait attaché (donc le flag needsDetach est à true)
	if (needsDetach) {
		vm->DetachCurrentThread();
	}
}