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
    @builtin(instance_index) instanceIndex: u32,
}

struct VertexOutput {
    @builtin(position) position: vec4<f32>,
    @location(0) worldCoord: vec2<f32>,
}

@group(0) @binding(0) var<uniform> uniforms: Uniforms;

const MAP_HEIGHT: f32 = 2160.0;
const GRID_DIVISIONS: f32 = 66.0;
const MAJOR_EVERY: f32 = 6.0;
const FADE_DISTANCE: f32 = 1400.0;
const NIGHT_COLOR: vec3<f32> = vec3<f32>(0.0024, 0.0073, 0.0145);
const DEEP_COLOR: vec3<f32> = vec3<f32>(0.0003, 0.001, 0.0024);
const MINOR_COLOR: vec3<f32> = vec3<f32>(0.0106, 0.0655, 0.0825);
const MAJOR_COLOR: vec3<f32> = vec3<f32>(0.0369, 0.2472, 0.2668);
const HALO_COLOR: vec3<f32> = vec3<f32>(0.0158, 0.1752, 0.1922);
const EDGE_COLOR: vec3<f32> = vec3<f32>(0.2872, 0.8272, 0.7622);
const EDGE_OUTER_WEIGHT: f32 = 0.45;
const SCANLINE_PERIOD: f32 = 3.0;
const SCANLINE_DIMMING: f32 = 0.7;

@vertex
fn vs_main(input: VertexInput) -> VertexOutput {
    var output: VertexOutput;

    var instanceOffset: f32 = 0.0;
    if (input.instanceIndex == 1u) {
        instanceOffset = -uniforms.worldWidth;
    } else if (input.instanceIndex == 2u) {
        instanceOffset = uniforms.worldWidth;
    }

    let position: vec2<f32> = input.position + vec2<f32>(instanceOffset, 0.0);
    output.position = uniforms.projTrans * vec4<f32>(position, 0.0, 1.0);
    output.worldCoord = position;

    return output;
}

fn lineDistance(coord: f32, offset: f32, period: f32) -> f32 {
    let phase: f32 = fract((coord - offset) / period);
    return min(phase, 1.0 - phase) * period;
}

fn lineCoverage(distance: f32, halfWidth: f32, pixel: f32) -> f32 {
    let start: f32 = max(distance - 0.5 * pixel, -halfWidth);
    let end: f32 = min(distance + 0.5 * pixel, halfWidth);
    return clamp((end - start) / pixel, 0.0, 1.0);
}

fn gridCoverage(coord: vec2<f32>, offset: f32, period: f32, halfWidth: f32, pixel: f32) -> f32 {
    let horizontal: f32 = lineCoverage(lineDistance(coord.x, offset, period), halfWidth, pixel);
    let vertical: f32 = lineCoverage(lineDistance(coord.y, offset, period), halfWidth, pixel);
    return max(horizontal, vertical);
}

@fragment
fn fs_main(input: VertexOutput) -> @location(0) vec4<f32> {
    let pixel: f32 = fwidth(input.worldCoord.y);
    let distance: f32 = max(-input.worldCoord.y, input.worldCoord.y - MAP_HEIGHT);
    let screenDistance: f32 = distance / pixel;
    let depth: f32 = smoothstep(0.0, FADE_DISTANCE, distance);

    let minorPeriod: f32 = uniforms.worldWidth / GRID_DIVISIONS;
    let majorPeriod: f32 = minorPeriod * MAJOR_EVERY;
    let offset: f32 = 0.5 * minorPeriod;
    let minor: f32 = gridCoverage(input.worldCoord, offset, minorPeriod, 0.5 * pixel, pixel);
    let major: f32 = gridCoverage(input.worldCoord, offset, majorPeriod, 0.75 * pixel, pixel);
    let gridFade: f32 = 1.0 - 0.65 * depth;

    let scanline: f32 = select(1.0, SCANLINE_DIMMING, fract(input.position.y / SCANLINE_PERIOD) < 0.34);
    let edgeRow: f32 = floor(screenDistance);
    let edge: f32 = select(select(0.0, EDGE_OUTER_WEIGHT, edgeRow == 1.0), 1.0, edgeRow == 0.0);

    var color: vec3<f32> = mix(NIGHT_COLOR, DEEP_COLOR, depth) * scanline;
    color = mix(color, MINOR_COLOR, minor * 0.7 * gridFade);
    color = mix(color, MAJOR_COLOR, major * gridFade);

    color += HALO_COLOR * exp(-screenDistance / 40.0) * 0.6;
    color = mix(color, EDGE_COLOR, edge);

    return vec4<f32>(color, 1.0);
}
