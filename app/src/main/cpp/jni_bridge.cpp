#include <jni.h>
#include <string>
#include <sstream>
#include <cstdio>
#include <cstring>
#include <cstdlib>
#include <unistd.h>
#include <sys/wait.h>
#include <signal.h>
#include <poll.h>

struct SF { FILE* in; FILE* out; pid_t pid; };

static bool wait_ready(FILE* out, int timeoutMs) {
    int fd = fileno(out);
    char buf[512];
    int elapsed = 0;
    while (elapsed < timeoutMs) {
        struct pollfd pfd;
        pfd.fd = fd;
        pfd.events = POLLIN;
        int r = poll(&pfd, 1, 100);
        elapsed += 100;
        if (r > 0) {
            if (!fgets(buf, sizeof(buf), out)) return false;
            if (strstr(buf, "readyok")) return true;
        } else if (r < 0) {
            return false;
        }
    }
    return false;
}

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
    if (!s->in || !s->out) return nullptr;
    signal(SIGPIPE, SIG_IGN);
    fprintf(s->in, "uci\nisready\n"); fflush(s->in);
    if (!wait_ready(s->out, 3000)) {
        kill(pid, SIGTERM);
        fclose(s->in); fclose(s->out);
        delete s;
        return nullptr;
    }
    return s;
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_chesscoach_StockfishEngine_nativeInit(JNIEnv* env, jobject, jstring path) {
    signal(SIGPIPE, SIG_IGN);
    const char* p = env->GetStringUTFChars(path, nullptr);
    SF* s = start_sf(p);
    env->ReleaseStringUTFChars(path, p);
    return (jlong)s;
}

extern "C" JNIEXPORT void JNICALL
Java_com_chesscoach_StockfishEngine_nativeSetSkill(JNIEnv*, jobject, jlong h, jint level) {
    SF* s = (SF*)h;
    if (!s) return;
    signal(SIGPIPE, SIG_IGN);
    fprintf(s->in, "setoption name Skill Level value %d\nisready\n", (int)level);
    fflush(s->in);
    wait_ready(s->out, 1500);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_chesscoach_StockfishEngine_nativeAnalyse(JNIEnv* env, jobject, jlong h, jstring fen, jint ms) {
    SF* s = (SF*)h;
    if (!s) return nullptr;
    signal(SIGPIPE, SIG_IGN);
    const char* f = env->GetStringUTFChars(fen, nullptr);
    fprintf(s->in, "position fen %s\ngo movetime %d\n", f, (int)ms);
    fflush(s->in);
    env->ReleaseStringUTFChars(fen, f);

    std::string best;
    int lastCp = 0, mate = 0, depth = 0;
    bool hasMate = false;
    char buf[512];
    int fd = fileno(s->out);
    while (true) {
        struct pollfd pfd; pfd.fd = fd; pfd.events = POLLIN;
        int r = poll(&pfd, 1, (int)ms + 2000);
        if (r <= 0) break;
        if (!fgets(buf, sizeof(buf), s->out)) break;
        if (strstr(buf, "info ")) {
            char* dp = strstr(buf, "depth ");
            if (dp) depth = atoi(dp + 6);
            char* cp = strstr(buf, "score cp ");
            if (cp) { lastCp = atoi(cp + 9); hasMate = false; }
            char* mt = strstr(buf, "score mate ");
            if (mt) { mate = atoi(mt + 11); hasMate = true; }
        }
        if (strncmp(buf, "bestmove ", 9) == 0) {
            std::istringstream iss(buf + 9);
            iss >> best;
            break;
        }
    }
    if (best.empty()) return nullptr;
    std::string score = hasMate ? ("M" + std::to_string(mate)) : std::to_string(lastCp);
    std::string out = best + "|" + score + "|" + std::to_string(depth);
    return env->NewStringUTF(out.c_str());
}

extern "C" JNIEXPORT void JNICALL
Java_com_chesscoach_StockfishEngine_nativeDestroy(JNIEnv*, jobject, jlong h) {
    SF* s = (SF*)h;
    if (!s) return;
    signal(SIGPIPE, SIG_IGN);
    fprintf(s->in, "quit\n"); fflush(s->in);
    kill(s->pid, SIGTERM);
    fclose(s->in); fclose(s->out);
    delete s;
}
