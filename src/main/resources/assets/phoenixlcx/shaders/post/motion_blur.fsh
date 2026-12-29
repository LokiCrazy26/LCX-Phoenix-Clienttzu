#version 330

uniform sampler2D InSampler;
uniform sampler2D PrevSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec3 now = texture(InSampler, texCoord).rgb;
    vec3 old = texture(PrevSampler, texCoord).rgb;
    fragColor = vec4(mix(now, old, 0.55), 1.0);
}
