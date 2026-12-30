#version 330

uniform sampler2D InSampler;
in vec2 texCoord;
out vec4 fragColor;

float luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
vec3 tex(vec2 uv) { return texture(InSampler, clamp(uv, 0.0, 1.0)).rgb; }

void main() {
    vec2 px = 1.0 / vec2(textureSize(InSampler, 0));
    vec3 c = tex(texCoord);
    float l = luma(c);
    c = mix(c, vec3(l * 1.2, l, l * 0.75), 0.85);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
