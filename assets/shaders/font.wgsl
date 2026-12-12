struct Uniforms {
    projTrans: mat4x4<f32>,
    worldWidth: f32,
    zoom: f32,
    time: f32, // unused
    showTerrain: f32, // unused
    colorProvinceSelected: vec4<f32>, // unused
}

struct VertexInput {
    @location(0) position: vec2<f32>,
    @location(1) texCoord: vec2<f32>,
    @builtin(instance_index) instanceIndex: u32,
}

struct VertexOutput {
    @builtin(position) position: vec4<f32>,
    @location(0) texCoord: vec2<f32>,
    @location(1) clipY: f32,
}

@group(0) @binding(0) var<uniform> uniforms: Uniforms;
@group(0) @binding(1) var texture: texture_2d<f32>;
@group(0) @binding(2) var textureSampler: sampler;

const LINE_HEIGHT: f32 = 64.0;
const WEIGHT: f32 = 0.27;
const OPACITY: f32 = 0.9;
const TEXT_COLOR: vec3<f32> = vec3<f32>(0.0, 0.0, 0.0);
const HALO_COLOR: vec3<f32> = vec3<f32>(0.62, 0.58, 0.48);
const HALO_PIXELS: f32 = 1.0;
const HALO_MAX_WIDTH: f32 = 0.2;
const HALO_OPACITY: f32 = 0.35;
const HIDDEN_SMALL_HEIGHT: f32 = 10.0;
const VISIBLE_SMALL_HEIGHT: f32 = 16.0;
const VISIBLE_LARGE_SCREEN_FRACTION: f32 = 1.0 / 6.0;
const HIDDEN_LARGE_SCREEN_FRACTION: f32 = 1.0 / 3.0;

@vertex
fn vs_main(input: VertexInput) -> VertexOutput {
    var output: VertexOutput;

    var instanceOffset: f32 = 0.0;
    if (input.instanceIndex == 1u) {
        instanceOffset = -uniforms.worldWidth;
    } else if (input.instanceIndex == 2u) {
        instanceOffset = uniforms.worldWidth;
    }

    output.position = uniforms.projTrans * vec4<f32>(input.position + vec2<f32>(instanceOffset, 0.0), 0.0, 1.0);
    output.texCoord = input.texCoord;
    output.clipY = output.position.y / output.position.w;

    return output;
}

fn median(r: f32, g: f32, b: f32) -> f32 {
    return max(min(r, g), min(max(r, g), b));
}

@fragment
fn fs_main(input: VertexOutput) -> @location(0) vec4<f32> {
    let atlasCoord: vec2<f32> = input.texCoord * vec2<f32>(textureDimensions(texture));
    let texelsPerPixel: f32 = max(length(dpdx(atlasCoord)), length(dpdy(atlasCoord)));
    let lineHeight: f32 = LINE_HEIGHT / texelsPerPixel;
    let screenFraction: f32 = lineHeight * abs(dpdy(input.clipY)) * 0.5;
    let sizeOpacity: f32 = smoothstep(HIDDEN_SMALL_HEIGHT, VISIBLE_SMALL_HEIGHT, lineHeight) * (1.0 - smoothstep(VISIBLE_LARGE_SCREEN_FRACTION, HIDDEN_LARGE_SCREEN_FRACTION, screenFraction));

    let msdf: vec4<f32> = textureSample(texture, textureSampler, input.texCoord);
    let dist: f32 = median(msdf.r, msdf.g, msdf.b) - 0.5 + WEIGHT;
    let distPerPixel: f32 = fwidth(dist);
    let textAlpha: f32 = clamp(dist / distPerPixel + 0.5, 0.0, 1.0);
    let haloDist: f32 = dist + min(HALO_PIXELS * distPerPixel, HALO_MAX_WIDTH);
    let haloAlpha: f32 = clamp(haloDist / distPerPixel + 0.5, 0.0, 1.0) * HALO_OPACITY;
    let coverage: f32 = textAlpha + haloAlpha * (1.0 - textAlpha);
    let alpha: f32 = coverage * OPACITY * sizeOpacity;
    if (alpha < 0.01) {
        discard;
    }

    let color: vec3<f32> = mix(HALO_COLOR, TEXT_COLOR, textAlpha / coverage);
    return vec4<f32>(color, alpha);
}
