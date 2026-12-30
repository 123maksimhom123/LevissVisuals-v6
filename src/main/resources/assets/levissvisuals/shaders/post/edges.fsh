#version 330

uniform sampler2D InSampler;
in vec2 texCoord;
out vec4 fragColor;

float luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
vec3 tex(vec2 uv) { return texture(InSampler, clamp(uv, 0.0, 1.0)).rgb; }

void main() {
    vec2 px = 1.0 / vec2(textureSize(InSampler, 0));
    vec3 c = tex(texCoord);
    float gx = luma(tex(texCoord + vec2(px.x, 0.0))) - luma(tex(texCoord - vec2(px.x, 0.0)));
    float gy = luma(tex(texCoord + vec2(0.0, px.y))) - luma(tex(texCoord - vec2(0.0, px.y)));
    float e = smoothstep(0.06, 0.3, length(vec2(gx, gy)));
    c += e * vec3(0.55, 0.25, 1.0);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
