#version 150
uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform vec2 BlurDir;
in vec2 texCoord;
out vec4 fragColor;
void main() {
    vec3 c = vec3(0.0);
    for (float i = -6.0; i <= 6.0; i++)
        c += texture(DiffuseSampler, texCoord + BlurDir * i * 1.5 / OutSize).rgb * (7.0 - abs(i));
    fragColor = vec4(c / 49.0, 1.0);
}
