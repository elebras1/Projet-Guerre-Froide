struct Uniforms {
    projTrans: mat4x4<f32>,
    worldWidth: f32,
    zoom: f32,
    time: f32,
    showTerrain: f32, // unused
    colorProvinceSelected: vec4<f32>, // unused
}

struct VertexInput {
    @location(0) position: vec2<f32>,
    @location(1) texCoord: vec2<f32>,
    @location(2) width: f32,
    @builtin(instance_index) instanceIndex: u32,
}

struct VertexOutput {
    @builtin(position) position: vec4<f32>,
    @location(0) texCoord: vec2<f32>,
    @location(1) width: f32,
    @location(2) mapCoord: vec2<f32>,
}

@group(0) @binding(0) var<uniform> uniforms: Uniforms;
@group(0) @binding(1) var texture: texture_2d<f32>;
@group(0) @binding(2) var textureSampler: sampler;
@group(0) @binding(3) var textureColorMapWater: texture_2d<f32>;
@group(0) @binding(4) var textureColorMapWaterSampler: sampler;

const MAP_SIZE: vec2<f32> = vec2<f32>(5616.0, 2160.0);
const RIVER_ZOOM_ALL: f32 = 0.6;
const RIVER_ZOOM_WIDEST: f32 = 3.5;
const RIVER_WIDEST: f32 = 0.9;
const RIVER_FADE_WIDTH: f32 = 0.1;
const DISPLAY_GAMMA: f32 = 2.2;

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
    output.width = input.width;
    output.mapCoord = input.position / MAP_SIZE;

    return output;
}

@fragment
fn fs_main(input: VertexOutput) -> @location(0) vec4<f32> {
    let scrolledCoords: vec2<f32> = vec2<f32>(input.texCoord.x, input.texCoord.y - uniforms.time);
    let body: vec4<f32> = textureSample(texture, textureSampler, scrolledCoords);
    let water: vec3<f32> = textureSample(textureColorMapWater, textureColorMapWaterSampler, input.mapCoord).rgb;
    let color: vec3<f32> = vec3<f32>(1.0) - vec3<f32>(0.8) * (vec3<f32>(1.0) - body.rgb * water);

    let widthThreshold: f32 = RIVER_WIDEST * clamp((uniforms.zoom - RIVER_ZOOM_ALL) / (RIVER_ZOOM_WIDEST - RIVER_ZOOM_ALL), 0.0, 1.0);
    let visibility: f32 = smoothstep(widthThreshold - RIVER_FADE_WIDTH, widthThreshold, input.width);

    return vec4<f32>(pow(color, vec3<f32>(DISPLAY_GAMMA)), body.a * visibility);
}
