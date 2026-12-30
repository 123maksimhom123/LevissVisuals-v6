#version 330

uniform sampler2D InSampler;
in vec2 texCoord;
out vec4 fragColor;

float luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
vec3 tex(vec2 uv) { return texture(InSampler, clamp(uv, 0.0, 1.0)).rgb; }

void main() {
    vec2 px = 1.0 / vec2(textureSize(InSampler, 0));
    vec3 c = tex(texCoord);
    vec3 sum = vec3(0.0);
    for (int x = -3; x <= 3; x++)
        for (int y = -3; y <= 3; y++)
            sum += max(tex(texCoord + vec2(x, y) * px * 3.0) - 0.65, 0.0);
    c += sum / 49.0 * 1.6;
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
