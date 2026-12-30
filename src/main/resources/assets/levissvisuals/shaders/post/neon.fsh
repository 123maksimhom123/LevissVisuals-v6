#version 330

uniform sampler2D InSampler;
in vec2 texCoord;
out vec4 fragColor;

float luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
vec3 tex(vec2 uv) { return texture(InSampler, clamp(uv, 0.0, 1.0)).rgb; }

void main() {
    vec2 px = 1.0 / vec2(textureSize(InSampler, 0));
    vec3 c = tex(texCoord);
    c = mix(c, c * mix(vec3(1.35, 0.65, 1.3), vec3(0.75, 1.15, 1.35), luma(c)), 0.75);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
