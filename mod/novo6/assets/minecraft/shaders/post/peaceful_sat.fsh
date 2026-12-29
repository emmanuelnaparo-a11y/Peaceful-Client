#version 150
uniform sampler2D InSampler;
layout(std140) uniform SatConfig {
    float Saturation;
};
in vec2 texCoord;
out vec4 fragColor;
void main() {
    float mode = floor(Saturation * .25);
    float sat = Saturation - 4.0 * mode;
    vec3 c = texture(InSampler, texCoord).rgb;
    if (mode > 0.5) {
        vec2 dir = mode > 3.5 ? vec2(0.0,1.0) : vec2(1.0,0.0);
        vec2 stepUV = dir * (mode > 3.5 ? mode-3.0 : mode) * 1.7 / vec2(textureSize(InSampler,0));
        for (int i=1;i<=3;i++){
            vec2 d=stepUV*float(i);
            c+=texture(InSampler,clamp(texCoord+d,vec2(.001),vec2(.999))).rgb;
            c+=texture(InSampler,clamp(texCoord-d,vec2(.001),vec2(.999))).rgb;
        }
        c/=7.0;
    }
    fragColor=vec4(mix(vec3(dot(c,vec3(.299,.587,.114))),c,sat),1.0);
}
