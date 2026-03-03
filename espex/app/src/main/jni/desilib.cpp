#include <jni.h>
#include <string>
#include "ESP.h"
#include "Hacks.h"
#include "obfuscate.h"
#include "menu.h"
ESP espOverlay;
int type=1,utype=2;
extern "C" JNIEXPORT void JNICALL
Java_com_nadigapp_desiespimportant_Overlay_DrawOn(JNIEnv *env, jclass , jobject espView, jobject canvas) {
    //You may need to comment this out if you are testing the app
    espOverlay = ESP(env, espView, canvas);
    if (espOverlay.isValid()){
        DrawESP(espOverlay, espOverlay.getWidth(), espOverlay.getHeight());
    }
}
extern "C" JNIEXPORT void JNICALL
Java_com_nadigapp_desiespimportant_Overlay_Close(JNIEnv *,  jobject ) {
   Close();
}
extern "C" JNIEXPORT void JNICALL
Java_com_nadigapp_desiespimportant_FloatLogo_SettingValue(JNIEnv *,  jobject ,jint code,jboolean jboolean1) {
    switch((int)code){
        case 1:
            isPlayerBox = jboolean1;   break;
        case 2:
            isPlayerLine = jboolean1;  break;
        case 3:
            isPlayerDist = jboolean1;  break;
        case 4:
            isPlayerHealth = jboolean1;  break;
        case 5:
            isPlayerName = jboolean1;  break;
        case 6:
            isPlayerHead = jboolean1;  break;
        case 7:
            isr360Alert = jboolean1;  break;
        case 8:
            isSkelton = jboolean1;  break;
        case 9:
            isGrenadeWarning = jboolean1;  break;
        case 10:
            isEnemyWeapon=jboolean1;  break;


    }
}


extern "C" {
    JNIEXPORT jobjectArray
    JNICALL
    Java_com_nadigapp_desiespimportant_FloatingModMenuService_getFeatureList(JNIEnv *env, jobject context) {
        jobjectArray ret;
        const char *features[] = {			
		//    OBFUSCATE("1_SeekBar_FPS_0_120"),
            OBFUSCATE("2_Toggle_ESP Line"),//1
			OBFUSCATE("3_Toggle_ESP Box"),//1
			OBFUSCATE("4_Toggle_ESP Health"),//1
			OBFUSCATE("5_Toggle_ESP Info"),//1
		//	OBFUSCATE("6_Toggle_ESP Weapon"),//1
			OBFUSCATE("8_Toggle_ESP 360"),//1
			OBFUSCATE("9_Toggle_ESP Count"),//1      
			OBFUSCATE("10_Toggle_AimBot"),//1
			OBFUSCATE("11_SeekBar_Aim Fov_0_500"),
			OBFUSCATE("12_SeekBar_Aim Dis_0_500"),
			OBFUSCATE("13_Toggle_Ignore Bot"),//1
			OBFUSCATE("14_Toggle_Ignore Knock"),//1
			OBFUSCATE("15_Toggle_Aim Collider"),
        };
        int Total_Feature = (sizeof features / sizeof features[0]);
        ret = (jobjectArray)
              env->NewObjectArray(Total_Feature, env->FindClass(OBFUSCATE("java/lang/String")),
                                  env->NewStringUTF(""));

        for (int i = 0; i < Total_Feature; i++)
            env->SetObjectArrayElement(ret, i, env->NewStringUTF(features[i]));

        return (ret);
    }


    JNIEXPORT void JNICALL
    Java_com_nadigapp_desiespimportant_Preferences_Changes(JNIEnv *env, jclass clazz, jobject obj,
                                            jint featNum, jstring featName, jint value,
                                            jboolean boolean, jstring str) {

        switch (featNum) {
        	
		case 1: {
    // Tìm class ESPView
    jclass viewCls = env->FindClass("com/nadigapp/desiespimportant/ESPView");
    // Lấy method ID của ChangeFps(int)
    jmethodID mid = env->GetStaticMethodID(viewCls,
                                           "ChangeFps",
                                           "(I)V");
    // Gọi static method với value từ SeekBar
    env->CallStaticVoidMethod(viewCls, mid, value);
    // Giải phóng local ref
    env->DeleteLocalRef(viewCls);
    break;
}
		
		
        case 2:
            lines = boolean;
            break;
			
		case 3:
            boxe = boolean;
            break;	
			
		case 4:
            isPlayerHealth = boolean;
            break;		
			
		case 5:
            infos = boolean;
            break;		
			
		case 6:
            weaponn = boolean;
            break;			
			
		case 7:
            targett = boolean;
            break;				
				
		case 8:
            is3600 = boolean;
            break;			
			
		case 9:
            counttt = boolean;
            break;				
			
			
		case 10:
            options.aimbotmode = boolean;
            break;
			
		case 11:
            options.aimingRange = value;
            break;	
			
		case 12:
            options.disc = value;
            break;		
			
		case 13:
            options.bott = boolean;
            break;			
			
			
		case 14:
            options.nockk = boolean;
            break;		
			
	    case 15:
			options.aimbotcoll = boolean;
			break;
			
			
		
			
			
				
      }   
  }

}





extern "C" JNIEXPORT jboolean JNICALL
Java_com_nadigapp_desiespimportant_Overlay_getReady(JNIEnv *, jclass ,int typeofgame) {
    int sockCheck=1;
    if (!Create()) {
        perror("Creation failed");
        return false;
    }
    setsockopt(sock,SOL_SOCKET,SO_REUSEADDR,&sockCheck, sizeof(int));
    if (!Bind()) {
        perror("Bind failed");
        return false;
    }

    if (!Listen()) {
        perror("Listen failed");
        return false;
    }
    if (Accept()) {
        SetValue sv{};
        sv.mode=typeofgame;
        sv.type=utype;
        send((void*)&sv,sizeof(sv));
       // Close();
        return true;
    }
}
