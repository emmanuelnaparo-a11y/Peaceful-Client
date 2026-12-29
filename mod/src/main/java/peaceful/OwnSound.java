package peaceful;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Util;
import org.lwjgl.openal.AL10;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.libc.LibCStdlib;
import java.io.File;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;

/** Toca o config/peaceful/hit.ogg do próprio usuário. */
final class OwnSound {
    private static final File DIR = FabricLoader.getInstance().getConfigDir().resolve("peaceful").toFile();
    private static final File FILE = new File(DIR, "hit.ogg");
    private static final int[] SOURCES = new int[4];
    private static int buffer, next;
    private static long loaded;

    static void openFolder() {
        DIR.mkdirs();
        Util.getOperatingSystem().open(DIR);
    }

    private static boolean load() {
        if (!FILE.isFile()) return false;
        if (loaded == FILE.lastModified() && AL10.alIsBuffer(buffer)) return true;
        for (int i = 0; i < SOURCES.length; i++) if (AL10.alIsSource(SOURCES[i])) { AL10.alDeleteSources(SOURCES[i]); SOURCES[i] = 0; }
        if (AL10.alIsBuffer(buffer)) AL10.alDeleteBuffers(buffer);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer channels = stack.mallocInt(1), rate = stack.mallocInt(1);
            ShortBuffer pcm = STBVorbis.stb_vorbis_decode_filename(FILE.getAbsolutePath(), channels, rate);
            if (pcm == null) { System.err.println("Peaceful: hit.ogg inválido"); return false; }
            buffer = AL10.alGenBuffers();
            AL10.alBufferData(buffer, channels.get(0) == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16, pcm, rate.get(0));
            LibCStdlib.free(pcm);
        }
        loaded = FILE.lastModified();
        return true;
    }

    static void play(float pitch, float volume) {
        if (!load()) return;
        next = (next + 1) % SOURCES.length;
        if (!AL10.alIsSource(SOURCES[next])) SOURCES[next] = AL10.alGenSources();
        int s = SOURCES[next];
        AL10.alSourceStop(s);
        AL10.alSourcei(s, AL10.AL_BUFFER, buffer);
        AL10.alSourcei(s, AL10.AL_SOURCE_RELATIVE, AL10.AL_TRUE);
        AL10.alSourcef(s, AL10.AL_PITCH, pitch);
        AL10.alSourcef(s, AL10.AL_GAIN, volume * MinecraftClient.getInstance().options.getSoundVolume(SoundCategory.MASTER));
        AL10.alSourcePlay(s);
    }
}
