#version 330

uniform sampler2D InSampler;
in vec2 texCoord;
out vec4 fragColor;

float luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
vec3 tex(vec2 uv) { return texture(InSampler, clamp(uv, 0.0, 1.0)).rgb; }

void main() {
    vec2 px = 1.0 / vec2(textureSize(InSampler, 0));
    vec3 c = tex(texCoord);
    vec2 d = (texCoord - 0.5) * 0.012;
    c = vec3(tex(texCoord + d).r, c.g, tex(texCoord - d).b);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
