struct Uniforms {
    projTrans: mat4x4<f32>,
    worldWidth: f32,
    zoom: f32, // unused
    time: f32, // unused
    showTerrain: f32, // unused
    colorProvinceSelected: vec4<f32>, // unused
}

struct VertexInput {
    @location(0) position: vec2<f32>,
    @location(1) texCoord: vec2<f32>,
    @location(2) state: vec3<f32>,
    @builtin(instance_index) instanceIndex: u32,
}

struct VertexOutput {
    @builtin(position) position: vec4<f32>,
    @location(0) texCoord: vec2<f32>,
    @location(1) state: vec3<f32>,
}

@group(0) @binding(0) var<uniform> uniforms: Uniforms;
@group(0) @binding(1) var texture: texture_2d<f32>;
@group(0) @binding(2) var textureSampler: sampler;

const ROW_HEIGHT: f32 = 0.25;
const REMAINING_ALPHA: f32 = 0.4;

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
    output.state = input.state;

    return output;
}

@fragment
fn fs_main(input: VertexOutput) -> @location(0) vec4<f32> {
    let dx = dpdx(input.texCoord);
    let dy = dpdy(input.texCoord);
    let outline = textureSampleGrad(texture, textureSampler, input.texCoord, dx, dy);
    let filled = textureSampleGrad(texture, textureSampler, input.texCoord + vec2<f32>(0.0, ROW_HEIGHT), dx, dy);
    let remaining = vec4<f32>(mix(filled.rgb, outline.rgb, outline.a), max(outline.a, filled.a * REMAINING_ALPHA));
    let color = select(remaining, filled, input.state.x <= input.state.y);
    return vec4<f32>(color.rgb, color.a * input.state.z);
}
