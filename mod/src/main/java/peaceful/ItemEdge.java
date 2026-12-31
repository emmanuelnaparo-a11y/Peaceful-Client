package peaceful;

import net.minecraft.client.MinecraftClient;
import static org.lwjgl.opengl.GL32C.*;

/** The hand pass has its own cleared depth. Sample it after queued models have flushed. */
public final class ItemEdge {
    private static boolean pending,failed;
    private static int program,vao,target,tint,radius;
    static int color(){
        Module m=Module.NSTUFF;
        if(Theme.global())return 0xff000000|Theme.rgb();
        return m.is("rainbow")?java.awt.Color.HSBtoRGB(System.currentTimeMillis()%3600/3600f,1,1):
                0xff000000|m.number("r")<<16|m.number("g")<<8|m.number("b");
    }

    public static void begin(){
        pending=false;
        var mc=MinecraftClient.getInstance();
        if(failed||!Module.NSTUFF.active()||mc.player==null||mc.options.hudHidden||
            !mc.options.getPerspective().isFirstPerson()||mc.player.isSpectator())return;
        var a=mc.player.getMainHandStack();
        var b=mc.player.getOffHandStack();
        pending=Module.NSTUFF.is("ench")?a.hasGlint()||b.hasGlint():!a.isEmpty()||!b.isEmpty();
    }
    private static int shader(int type,String src){
        int id=glCreateShader(type);
        glShaderSource(id,src);
        glCompileShader(id);
        if(glGetShaderi(id,GL_COMPILE_STATUS)==0)throw new IllegalStateException(glGetShaderInfoLog(id));
        return id;
    }
    private static void init(){
        int vs=shader(GL_VERTEX_SHADER,"""
            #version 150
            void main(){
                vec2 p=vec2((gl_VertexID<<1)&2,gl_VertexID&2);
                gl_Position=vec4(p*2.-1.,0.,1.);
            }
            """);
        int fs=shader(GL_FRAGMENT_SHADER,"""
            #version 150
            uniform sampler2D depthMap;
            uniform vec3 tint;
            uniform float radius;
            out vec4 frag;
            void main(){
                ivec2 p=ivec2(gl_FragCoord.xy),end=textureSize(depthMap,0)-1;
                if(texelFetch(depthMap,p,0).r<1.)discard;
                const vec2 taps[12]=vec2[12](
                    vec2(1,0),vec2(-1,0),vec2(0,1),vec2(0,-1),
                    vec2(.707,.707),vec2(.707,-.707),vec2(-.707,.707),vec2(-.707,-.707),
                    vec2(.5,0),vec2(-.5,0),vec2(0,.5),vec2(0,-.5));
                for(int i=0;i<12;i++){
                    ivec2 q=p+ivec2(round(taps[i]*radius));
                    if(texelFetch(depthMap,clamp(q,ivec2(0),end),0).r<1.){
                        frag=vec4(tint,1.);
                        return;
                    }
                }
                discard;
            }
            """);
        program=glCreateProgram();
        glAttachShader(program,vs);glAttachShader(program,fs);glLinkProgram(program);
        glDeleteShader(vs);glDeleteShader(fs);
        if(glGetProgrami(program,GL_LINK_STATUS)==0)throw new IllegalStateException(glGetProgramInfoLog(program));
        vao=glGenVertexArrays();target=glGenFramebuffers();
        radius=glGetUniformLocation(program,"radius");tint=glGetUniformLocation(program,"tint");
    }
    public static void finish(){
        if(!pending)return;
        pending=false;
        try{
            var fb=MinecraftClient.getInstance().getFramebuffer();
            int col=fb.getColorAttachment(),dep=fb.getDepthAttachment();
            if(col<=0||dep<=0)return;
            if(program==0)init();
            paint(col,dep,fb.textureWidth,fb.textureHeight);
        }catch(RuntimeException e){
            failed=true;
            System.err.println("Peaceful Outline: "+e);
        }
    }
    private static void paint(int col,int dep,int w,int h){
        int prev=glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING),prog=glGetInteger(GL_CURRENT_PROGRAM);
        int array=glGetInteger(GL_VERTEX_ARRAY_BINDING),unit=glGetInteger(GL_ACTIVE_TEXTURE);
        int[] viewport=new int[4];glGetIntegerv(GL_VIEWPORT,viewport);
        boolean blend=glIsEnabled(GL_BLEND),depth=glIsEnabled(GL_DEPTH_TEST),scissor=glIsEnabled(GL_SCISSOR_TEST);
        glActiveTexture(GL_TEXTURE0);
        int texture=glGetInteger(GL_TEXTURE_BINDING_2D);
        boolean samplers=org.lwjgl.opengl.GL.getCapabilities().OpenGL33;
        int sampler=samplers?glGetInteger(org.lwjgl.opengl.GL33C.GL_SAMPLER_BINDING):0;
        try{
            glBindFramebuffer(GL_DRAW_FRAMEBUFFER,target);
            glFramebufferTexture2D(GL_DRAW_FRAMEBUFFER,GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,col,0);
            if(glCheckFramebufferStatus(GL_DRAW_FRAMEBUFFER)!=GL_FRAMEBUFFER_COMPLETE)return;
            glViewport(0,0,w,h);
            glDisable(GL_BLEND);glDisable(GL_DEPTH_TEST);glDisable(GL_SCISSOR_TEST);
            glUseProgram(program);glBindVertexArray(vao);
            if(sampler!=0)org.lwjgl.opengl.GL33C.glBindSampler(0,0);
            glBindTexture(GL_TEXTURE_2D,dep);
            int c=color();
            glUniform3f(tint,(c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f);
            glUniform1f(radius,Math.max(1f,Module.NSTUFF.number("width")*h/12000f));
            glDrawArrays(GL_TRIANGLES,0,3);
        }finally{
            glBindTexture(GL_TEXTURE_2D,texture);
            if(sampler!=0)org.lwjgl.opengl.GL33C.glBindSampler(0,sampler);
            glActiveTexture(unit);glBindVertexArray(array);glUseProgram(prog);
            if(blend)glEnable(GL_BLEND);
            if(depth)glEnable(GL_DEPTH_TEST);
            if(scissor)glEnable(GL_SCISSOR_TEST);
            glBindFramebuffer(GL_DRAW_FRAMEBUFFER,prev);
            glViewport(viewport[0],viewport[1],viewport[2],viewport[3]);
        }
    }
}
