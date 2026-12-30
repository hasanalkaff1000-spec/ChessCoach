#include <jni.h>
#include <string>
#include <sstream>
#include <cstdio>
#include <cstring>
#include <unistd.h>
#include <sys/wait.h>
#include <signal.h>

struct SF { FILE* in; FILE* out; pid_t pid; };

static SF* start_sf(const char* path) {
    int pin[2], pout[2];
    if (pipe(pin) < 0 || pipe(pout) < 0) return nullptr;
    pid_t pid = fork();
    if (pid == 0) {
        dup2(pin[0], STDIN_FILENO);
        dup2(pout[1], STDOUT_FILENO);
        close(pin[0]); close(pin[1]); close(pout[0]); close(pout[1]);
        execl(path, path, (char*)nullptr);
        _exit(127);
    }
    close(pin[0]); close(pout[1]);
    SF* s = new SF{ fdopen(pin[1], "w"), fdopen(pout[0], "r"), pid };
    fprintf(s->in, "uci\nisready\n"); fflush(s->in);
    char buf[256];
    while (fgets(buf, sizeof(buf), s->out)) if (strstr(buf, "readyok")) break;
    return s;
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_chesscoach_StockfishEngine_nativeInit(JNIEnv* env, jobject, jstring path) {
    const char* p = env->GetStringUTFChars(path, nullptr);
    SF* s = start_sf(p);
    env->ReleaseStringUTFChars(path, p);
    return (jlong)s;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_chesscoach_StockfishEngine_nativeAnalyse(JNIEnv* env, jobject, jlong h, jstring fen, jint ms) {
    SF* s = (SF*)h;
    if (!s) return nullptr;
    const char* f = env->GetStringUTFChars(fen, nullptr);
    fprintf(s->in, "position fen %s\ngo movetime %d\n", f, ms);
    fflush(s->in);
    env->ReleaseStringUTFChars(fen, f);
    std::string best;
    char buf[512];
    while (fgets(buf, sizeof(buf), s->out)) {
        if (strncmp(buf, "bestmove ", 9) == 0) {
            std::istringstream iss(buf + 9);
            iss >> best;
            break;
        }
    }
    return best.empty() ? nullptr : env->NewStringUTF(best.c_str());
}

extern "C" JNIEXPORT void JNICALL
Java_com_chesscoach_StockfishEngine_nativeDestroy(JNIEnv*, jobject, jlong h) {
    SF* s = (SF*)h;
    if (!s) return;
    fprintf(s->in, "quit\n"); fflush(s->in);
    kill(s->pid, SIGTERM);
    fclose(s->in); fclose(s->out);
    delete s;
}
