struct Uniforms {
    projTrans: mat4x4<f32>,
    worldWidth: f32,
    zoom: f32,
    time: f32,
    showTerrain: f32,
    colorProvinceSelected: vec4<f32>,
}

struct VertexInput {
    @location(0) position: vec2<f32>,
    @location(1) texCoord: vec2<f32>,
    @builtin(instance_index) instanceIndex: u32,
}

struct VertexOutput {
    @builtin(position) position: vec4<f32>,
    @location(0) texCoord: vec2<f32>,
}

struct Cell {
    topLeft: u32,
    topRight: u32,
    bottomLeft: u32,
    bottomRight: u32,
    north: vec2<f32>,
    south: vec2<f32>,
    west: vec2<f32>,
    east: vec2<f32>,
    centre: vec2<f32>,
    northActive: bool,
    southActive: bool,
    westActive: bool,
    eastActive: bool,
}

struct Borders {
    own: u32,
    other: u32,
    ownDistance: f32,
    countryDistance: f32,
    regionDistance: f32,
    provinceDistance: f32,
    frontDistance: f32,
    frontTone: u32,
}

struct Terrain {
    colour: vec4<f32>,
    meanGrey: f32,
}

@group(0) @binding(0) var<uniform> uniforms: Uniforms;
@group(0) @binding(1) var textureProvinces: texture_2d<f32>;
@group(0) @binding(2) var textureProvincesSampler: sampler;
@group(0) @binding(3) var textureMapMode: texture_2d<f32>;
@group(0) @binding(4) var textureMapModeSampler: sampler;
@group(0) @binding(5) var textureColorMapWater: texture_2d<f32>;
@group(0) @binding(6) var textureColorMapWaterSampler: sampler;
@group(0) @binding(7) var textureWaterNormal: texture_2d<f32>;
@group(0) @binding(8) var textureWaterNormalSampler: sampler;
@group(0) @binding(9) var textureTerrain: texture_2d<f32>;
@group(0) @binding(10) var textureTerrainSampler: sampler;
@group(0) @binding(11) var textureTerrainsheet: texture_2d_array<f32>;
@group(0) @binding(12) var textureTerrainsheetSampler: sampler;
@group(0) @binding(13) var textureColormap: texture_2d<f32>;
@group(0) @binding(14) var textureColormapSampler: sampler;
@group(0) @binding(15) var textureProvincesStripes: texture_2d<f32>;
@group(0) @binding(16) var textureProvincesStripesSampler: sampler;
@group(0) @binding(17) var textureStripes: texture_2d<f32>;
@group(0) @binding(18) var textureStripesSampler: sampler;
@group(0) @binding(19) var textureOverlayTile: texture_2d<f32>;
@group(0) @binding(20) var textureOverlayTileSampler: sampler;
@group(0) @binding(21) var textureProvincesData: texture_2d<f32>;
@group(0) @binding(22) var textureProvincesFronts: texture_2d<f32>;

const MAP_SIZE: vec2<f32> = vec2<f32>(5616.0, 2160.0);
const MAP_WIDTH: i32 = 5616;
const MAP_HEIGHT: i32 = 2160;
const XX: f32 = 1.0 / 5616.0;
const YY: f32 = 1.0 / 2160.0;
const PIX: vec2<f32> = vec2<f32>(XX, YY);

const KNIGHT_SHIFT: f32 = 0.25;
const NO_BORDER: f32 = 1.0e4;
const LAND_ALPHA: f32 = 0.75;
const SEA_ZONE_ALPHA: f32 = 0.25;
const SEA_ZONE_STRENGTH: f32 = 0.35;
const CLOSE_ZOOM_FULL: f32 = 0.7;
const CLOSE_ZOOM_NONE: f32 = 0.9;
const PROVINCE_BORDER_ZOOM_FULL: f32 = 0.5;
const PROVINCE_BORDER_ZOOM_NONE: f32 = 0.6;
const PROVINCE_BORDER_OPACITY: f32 = 0.6;
const TERRAIN_TILE_SIZE: f32 = 16.0;
const TERRAIN_RELIEF: f32 = 1.5;
const COLORMAP_LAND_MEAN_GREY: f32 = 0.49;
const POLITICAL_DESATURATION: f32 = 0.3;
const POLITICAL_GAMMA: f32 = 1.3;
const WATER_MEAN_LIGHT: f32 = 0.67;
const OVERLAY_MEAN: f32 = 0.58;
const OVERLAY_REPEAT: f32 = 11.0;
const DISPLAY_GAMMA: f32 = 2.2;
const STRIPES_SCALE: vec2<f32> = vec2<f32>(512.0, 512.0 * 2160.0 / 5616.0);
const COUNTRY_HALF_WIDTH: f32 = 0.35;
const HIGHLIGHT_BIT: u32 = 0x80000000u;
const HIGHLIGHT_COLOR: vec3<f32> = vec3<f32>(0.35, 0.95, 0.95);
const HIGHLIGHT_STRENGTH: f32 = 0.45;
const REGION_HALF_WIDTH: f32 = 0.23;
const PROVINCE_HALF_WIDTH: f32 = 0.1;
const COUNTRY_BORDER_COLOR: vec3<f32> = vec3<f32>(0.74, 0.26, 0.22);
const REGION_BORDER_COLOR: vec3<f32> = vec3<f32>(0.13, 0.16, 0.20);
const PROVINCE_BORDER_COLOR: vec3<f32> = vec3<f32>(0.13, 0.16, 0.20);
const FRONT_MIN_HALF_WIDTH: f32 = 0.3;
const FRONT_MAX_HALF_WIDTH: f32 = 1.2;
const FRONT_PIXEL_HALF_WIDTH: f32 = 2.5;
const FRONT_OUTLINE_PIXELS: f32 = 0.75;
const FRONT_MAX_REACH: f32 = 1.5;
const FRONT_OUTLINE_COLOR: vec3<f32> = vec3<f32>(0.04, 0.04, 0.04);
const FRONT_NEUTRAL_COLOR: vec3<f32> = vec3<f32>(0.55, 0.45, 0.35);
const FRONT_PLAYER_COLOR: vec3<f32> = vec3<f32>(0.30, 0.55, 1.0);
const FRONT_ENEMY_COLOR: vec3<f32> = vec3<f32>(1.0, 0.25, 0.20);

const GREYIFY: vec3<f32> = vec3<f32>(0.212671, 0.715160, 0.072169);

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

    return output;
}

fn loadProvince(coord: vec2<i32>) -> u32 {
    let x = (coord.x % MAP_WIDTH + MAP_WIDTH) % MAP_WIDTH;
    let y = clamp(coord.y, 0, MAP_HEIGHT - 1);
    return pack4x8unorm(textureLoad(textureProvinces, vec2<i32>(x, y), 0));
}

fn provinceId(texel: u32) -> u32 {
    return texel & 0xFFFFFFu;
}

fn provinceKey(province: u32) -> vec2<i32> {
    return vec2<i32>(i32(province & 0xFFu), i32((province >> 8u) & 0xFFu));
}

fn edgeShift(texel: u32, offset: u32) -> f32 {
    let code = (texel >> offset) & 3u;
    return select(select(0.0, -KNIGHT_SHIFT, code == 1u), KNIGHT_SHIFT, code == 2u);
}

fn cross2(a: vec2<f32>, b: vec2<f32>) -> f32 {
    return a.x * b.y - a.y * b.x;
}

fn segmentDistance(position: vec2<f32>, start: vec2<f32>, end: vec2<f32>) -> f32 {
    let segment = end - start;
    let t = clamp(dot(position - start, segment) / dot(segment, segment), 0.0, 1.0);
    return length(position - start - segment * t);
}

fn loadCell(corner: vec2<i32>, centre: vec2<f32>) -> Cell {
    let topLeft = loadProvince(corner + vec2<i32>(-1, -1));
    let topRight = loadProvince(corner + vec2<i32>(0, -1));
    let bottomLeft = loadProvince(corner + vec2<i32>(-1, 0));
    var cell: Cell;
    cell.topLeft = provinceId(topLeft);
    cell.topRight = provinceId(topRight);
    cell.bottomLeft = provinceId(bottomLeft);
    cell.bottomRight = provinceId(loadProvince(corner));
    cell.northActive = cell.topLeft != cell.topRight;
    cell.southActive = cell.bottomLeft != cell.bottomRight;
    cell.westActive = cell.topLeft != cell.bottomLeft;
    cell.eastActive = cell.topRight != cell.bottomRight;
    cell.centre = centre;
    cell.north = centre + vec2<f32>(edgeShift(topLeft, 24u), -0.5);
    cell.south = centre + vec2<f32>(edgeShift(bottomLeft, 24u), 0.5);
    cell.west = centre + vec2<f32>(-0.5, edgeShift(topLeft, 26u));
    cell.east = centre + vec2<f32>(0.5, edgeShift(topRight, 26u));
    return cell;
}

fn activeEdges(cell: Cell) -> i32 {
    return i32(cell.northActive) + i32(cell.southActive) + i32(cell.westActive) + i32(cell.eastActive);
}

fn diagonalCell(cell: Cell) -> bool {
    return activeEdges(cell) == 4 && (cell.topLeft == cell.bottomRight || cell.topRight == cell.bottomLeft);
}

fn mainDiagonalConnected(cell: Cell) -> bool {
    return cell.topLeft == cell.bottomRight && (cell.topRight != cell.bottomLeft || cell.topLeft > cell.topRight);
}

fn sideOf(position: vec2<f32>, start: vec2<f32>, end: vec2<f32>, reference: vec2<f32>, inside: u32, outside: u32) -> u32 {
    let direction = end - start;
    return select(outside, inside, cross2(direction, position - start) * cross2(direction, reference - start) > 0.0);
}

fn cellProvince(cell: Cell, position: vec2<f32>) -> u32 {
    let edges = activeEdges(cell);
    let topLeftCentre = cell.centre + vec2<f32>(-0.5, -0.5);
    let topRightCentre = cell.centre + vec2<f32>(0.5, -0.5);
    let bottomLeftCentre = cell.centre + vec2<f32>(-0.5, 0.5);
    let bottomRightCentre = cell.centre + vec2<f32>(0.5, 0.5);
    if (edges == 0) {
        return cell.topLeft;
    }
    if (edges == 2) {
        if (cell.northActive && cell.eastActive) {
            return sideOf(position, cell.north, cell.east, topRightCentre, cell.topRight, cell.topLeft);
        }
        if (cell.northActive && cell.westActive) {
            return sideOf(position, cell.north, cell.west, topLeftCentre, cell.topLeft, cell.topRight);
        }
        if (cell.southActive && cell.westActive) {
            return sideOf(position, cell.west, cell.south, bottomLeftCentre, cell.bottomLeft, cell.topLeft);
        }
        if (cell.southActive && cell.eastActive) {
            return sideOf(position, cell.east, cell.south, bottomRightCentre, cell.bottomRight, cell.topLeft);
        }
        if (cell.northActive && cell.southActive) {
            return sideOf(position, cell.north, cell.south, topLeftCentre, cell.topLeft, cell.topRight);
        }
        return sideOf(position, cell.west, cell.east, topLeftCentre, cell.topLeft, cell.bottomLeft);
    }
    if (diagonalCell(cell)) {
        if (mainDiagonalConnected(cell)) {
            let topRight = sideOf(position, cell.north, cell.east, topRightCentre, cell.topRight, cell.topLeft);
            return sideOf(position, cell.west, cell.south, bottomLeftCentre, cell.bottomLeft, topRight);
        }
        let topLeft = sideOf(position, cell.north, cell.west, topLeftCentre, cell.topLeft, cell.topRight);
        return sideOf(position, cell.east, cell.south, bottomRightCentre, cell.bottomRight, topLeft);
    }
    let offset = position - cell.centre;
    let north = cross2(cell.north - cell.centre, offset);
    let east = cross2(cell.east - cell.centre, offset);
    let south = cross2(cell.south - cell.centre, offset);
    let west = cross2(cell.west - cell.centre, offset);
    if (cell.northActive && cell.eastActive && north > 0.0 && east < 0.0) {
        return cell.topRight;
    }
    if (cell.eastActive && cell.southActive && east >= 0.0 && south < 0.0) {
        return cell.bottomRight;
    }
    if (cell.southActive && cell.westActive && south >= 0.0 && west < 0.0) {
        return cell.bottomLeft;
    }
    if (cell.westActive && cell.northActive && west >= 0.0 && north <= 0.0) {
        return cell.topLeft;
    }
    if (!cell.northActive || !cell.westActive) {
        return cell.topLeft;
    }
    if (!cell.southActive) {
        return cell.bottomLeft;
    }
    return cell.topRight;
}

fn loadData(province: u32) -> u32 {
    return pack4x8unorm(textureLoad(textureProvincesData, provinceKey(province), 0));
}

fn loadFronts(province: u32) -> u32 {
    return pack4x8unorm(textureLoad(textureProvincesFronts, provinceKey(province), 0));
}

fn frontSlotTone(slot: u32, other: u32) -> u32 {
    if (slot == 0u) {
        return 0u;
    }
    let low = other & 0xFFFFu;
    let high = other >> 16u;
    let lowMatch = low != 0u && (low >> 3u) == (slot >> 3u) && (low & 1u) != (slot & 1u);
    let highMatch = high != 0u && (high >> 3u) == (slot >> 3u) && (high & 1u) != (slot & 1u);
    return select(0u, ((slot >> 1u) & 3u) + 1u, lowMatch || highMatch);
}

fn frontLink(own: u32, other: u32) -> u32 {
    let low = frontSlotTone(own & 0xFFFFu, other);
    return select(frontSlotTone(own >> 16u, other), low, low != 0u);
}

fn addSegment(borders: ptr<function, Borders>, position: vec2<f32>, start: vec2<f32>, end: vec2<f32>, first: u32, second: u32, reach: f32, frontReach: f32) {
    let distance = segmentDistance(position, start, end);
    let firstIsOwn = first == (*borders).own;
    if ((firstIsOwn || second == (*borders).own) && distance < (*borders).ownDistance) {
        (*borders).ownDistance = distance;
        (*borders).other = select(first, second, firstIsOwn);
    }
    if (distance < frontReach && distance < (*borders).frontDistance) {
        let secondIsOwn = second == (*borders).own;
        let link = frontLink(loadFronts(select(first, second, secondIsOwn)), loadFronts(select(second, first, secondIsOwn)));
        if (link != 0u) {
            (*borders).frontDistance = distance;
            (*borders).frontTone = link - 1u;
        }
    }
    if (distance >= reach) {
        return;
    }
    let firstData = loadData(first) & ~HIGHLIGHT_BIT;
    let secondData = loadData(second) & ~HIGHLIGHT_BIT;
    let firstOwner = firstData & 0xFFFFu;
    let secondOwner = secondData & 0xFFFFu;
    if (firstOwner == 0u && secondOwner == 0u) {
        return;
    }
    if (firstOwner == 0u || secondOwner == 0u) {
        (*borders).provinceDistance = min((*borders).provinceDistance, distance);
    } else if (firstOwner != secondOwner) {
        (*borders).countryDistance = min((*borders).countryDistance, distance);
    } else if (firstData != secondData) {
        (*borders).regionDistance = min((*borders).regionDistance, distance);
    } else {
        (*borders).provinceDistance = min((*borders).provinceDistance, distance);
    }
}

fn addCellSegments(borders: ptr<function, Borders>, cell: Cell, position: vec2<f32>, reach: f32, frontReach: f32) {
    let edges = activeEdges(cell);
    if (edges == 0) {
        return;
    }
    if (edges == 2) {
        if (cell.northActive && cell.eastActive) {
            addSegment(borders, position, cell.north, cell.east, cell.topRight, cell.topLeft, reach, frontReach);
        } else if (cell.northActive && cell.westActive) {
            addSegment(borders, position, cell.north, cell.west, cell.topLeft, cell.topRight, reach, frontReach);
        } else if (cell.southActive && cell.westActive) {
            addSegment(borders, position, cell.west, cell.south, cell.bottomLeft, cell.topLeft, reach, frontReach);
        } else if (cell.southActive && cell.eastActive) {
            addSegment(borders, position, cell.east, cell.south, cell.bottomRight, cell.topLeft, reach, frontReach);
        } else if (cell.northActive && cell.southActive) {
            addSegment(borders, position, cell.north, cell.south, cell.topLeft, cell.topRight, reach, frontReach);
        } else {
            addSegment(borders, position, cell.west, cell.east, cell.topLeft, cell.bottomLeft, reach, frontReach);
        }
        return;
    }
    if (diagonalCell(cell)) {
        if (mainDiagonalConnected(cell)) {
            addSegment(borders, position, cell.north, cell.east, cell.topRight, cell.topLeft, reach, frontReach);
            addSegment(borders, position, cell.west, cell.south, cell.bottomLeft, cell.topLeft, reach, frontReach);
        } else {
            addSegment(borders, position, cell.north, cell.west, cell.topLeft, cell.topRight, reach, frontReach);
            addSegment(borders, position, cell.east, cell.south, cell.bottomRight, cell.topRight, reach, frontReach);
        }
        return;
    }
    if (cell.northActive) {
        addSegment(borders, position, cell.north, cell.centre, cell.topLeft, cell.topRight, reach, frontReach);
    }
    if (cell.southActive) {
        addSegment(borders, position, cell.south, cell.centre, cell.bottomLeft, cell.bottomRight, reach, frontReach);
    }
    if (cell.westActive) {
        addSegment(borders, position, cell.west, cell.centre, cell.topLeft, cell.bottomLeft, reach, frontReach);
    }
    if (cell.eastActive) {
        addSegment(borders, position, cell.east, cell.centre, cell.topRight, cell.bottomRight, reach, frontReach);
    }
}

fn findBorders(uv: vec2<f32>, reach: f32, frontHalfWidth: f32, pixel: f32) -> Borders {
    let corner = vec2<i32>(floor(uv + vec2<f32>(0.5)));
    let position = uv - vec2<f32>(corner);
    let ownCell = loadCell(corner, vec2<f32>(0.0));

    var borders: Borders;
    borders.own = cellProvince(ownCell, position);
    borders.other = borders.own;
    borders.ownDistance = NO_BORDER;
    borders.countryDistance = NO_BORDER;
    borders.regionDistance = NO_BORDER;
    borders.provinceDistance = NO_BORDER;
    borders.frontDistance = NO_BORDER;
    borders.frontTone = 0u;

    let frontReach = select(0.0, min(frontHalfWidth + (0.5 + FRONT_OUTLINE_PIXELS) * pixel, FRONT_MAX_REACH), loadFronts(borders.own) != 0u);
    let radius = max(max(reach, frontReach), 0.5 * pixel);
    var low = vec2<i32>(-1);
    var high = vec2<i32>(1);
    if (radius <= 0.5) {
        low = select(vec2<i32>(0), vec2<i32>(-1), position < vec2<f32>(0.0));
        high = low + vec2<i32>(1);
    }
    for (var j: i32 = low.y; j <= high.y; j++) {
        for (var i: i32 = low.x; i <= high.x; i++) {
            let offset = vec2<i32>(i, j);
            addCellSegments(&borders, loadCell(corner + offset, vec2<f32>(offset)), position, reach, frontReach);
        }
    }
    return borders;
}

fn countryHalfWidth(pixel: f32) -> f32 {
    return min(COUNTRY_HALF_WIDTH, 0.5 - 0.5 * pixel);
}

fn lineCoverage(distance: f32, halfWidth: f32, pixel: f32) -> f32 {
    let halfPixel = 0.5 * pixel;
    let visibleHalfWidth = max(halfWidth, halfPixel);
    return clamp((min(distance + visibleHalfWidth, halfPixel) - max(distance - visibleHalfWidth, -halfPixel)) / pixel, 0.0, 1.0);
}

fn getWaterClose(texCoord: vec2<f32>) -> vec3<f32> {
    let wrap: f32 = 0.8;
    let waveModOne: f32 = 3.0;
    let waveModTwo: f32 = 4.0;
    let specValueOne: f32 = 20.0;
    let specValueTwo: f32 = 5.0;

    let depthColor: vec3<f32> = textureSample(textureColorMapWater, textureColorMapWaterSampler, texCoord).rgb;

    var modifiedTexCoord: vec2<f32> = texCoord * 25.0;
    modifiedTexCoord = modifiedTexCoord + uniforms.time * 0.002;

    let eyeDirection: vec3<f32> = vec3<f32>(0.0, 1.0, 1.0);
    let lightDirection: vec3<f32> = vec3<f32>(0.0, 1.0, 1.0);

    let coordA: vec2<f32> = modifiedTexCoord * 3.0 + vec2<f32>(0.10, 0.10);
    var coordB: vec2<f32> = modifiedTexCoord * 1.0 + vec2<f32>(0.00, 0.10);
    var coordC: vec2<f32> = modifiedTexCoord * 2.0 + vec2<f32>(0.00, 0.15);
    var coordD: vec2<f32> = modifiedTexCoord * 5.0 + vec2<f32>(0.00, 0.30);

    let vBumpA: vec4<f32> = textureSample(textureWaterNormal, textureWaterNormalSampler, coordA);
    coordB += vec2<f32>(0.03, 0.05) * uniforms.time;
    let vBumpB: vec4<f32> = textureSample(textureWaterNormal, textureWaterNormalSampler, coordB);
    coordC += vec2<f32>(0.02, 0.07) * uniforms.time;
    let vBumpC: vec4<f32> = textureSample(textureWaterNormal, textureWaterNormalSampler, coordC);
    coordD += vec2<f32>(0.06, 0.02) * uniforms.time;
    let vBumpD: vec4<f32> = textureSample(textureWaterNormal, textureWaterNormalSampler, coordD);

    let vBumpTex: vec3<f32> = normalize(waveModOne * (vBumpA.xyz + vBumpB.xyz + vBumpC.xyz + vBumpD.xyz) - waveModTwo);

    let eyeDir: vec3<f32> = normalize(eyeDirection);
    var ndotL: f32 = max(dot(eyeDir, (vBumpTex / 2.0)), 0.0);
    ndotL = clamp((ndotL + wrap) / (1.0 + wrap), 0.0, 1.0);

    let reflVector: vec3<f32> = -reflect(lightDirection, vBumpTex);
    var specular: f32 = dot(normalize(reflVector), eyeDir);
    specular = clamp(specular, 0.0, 1.0);
    specular = pow(specular, specValueOne);

    return depthColor * ndotL / WATER_MEAN_LIGHT + specular / specValueTwo;
}

fn getOverlay(texCoord: vec2<f32>) -> vec4<f32> {
    let overlay: vec4<f32> = textureSample(textureOverlayTile, textureOverlayTileSampler, texCoord * vec2<f32>(OVERLAY_REPEAT, OVERLAY_REPEAT * MAP_SIZE.y / MAP_SIZE.x));
    return vec4<f32>(overlay.rgb - vec3<f32>(OVERLAY_MEAN - 0.5), overlay.a);
}

fn getWaterFar(texCoord: vec2<f32>) -> vec4<f32> {
    let waterColor: vec3<f32> = textureSample(textureColorMapWater, textureColorMapWaterSampler, texCoord).rgb;
    var overlayColor: vec4<f32> = getOverlay(texCoord);
    if (overlayColor.r < 0.5) {
        overlayColor = vec4(2.0 * overlayColor.r * waterColor.r,2.0 * overlayColor.g * waterColor.g,2.0 * overlayColor.b * waterColor.b,overlayColor.a);
    } else {
        overlayColor = vec4(1.0 - 2.0 * (1.0 - overlayColor.r) * (1.0 - waterColor.r),1.0 - 2.0 * (1.0 - overlayColor.g) * (1.0 - waterColor.g),1.0 - 2.0 * (1.0 - overlayColor.b) * (1.0 - waterColor.b),overlayColor.a);
    }

    return overlayColor;
}

fn getTerrainLayer(corner: vec2<f32>, texCoord: vec2<f32>) -> i32 {
    let index: f32 = textureSample(textureTerrain, textureTerrainSampler, floor(texCoord * MAP_SIZE + vec2<f32>(0.5, 0.5)) / MAP_SIZE + 0.5 * PIX * corner).r;
    return i32(floor(index * 256.0));
}

fn getTerrainMean(layer: i32) -> vec3<f32> {
    return textureSampleLevel(textureTerrainsheet, textureTerrainsheetSampler, vec2<f32>(0.5, 0.5), layer, f32(textureNumLevels(textureTerrainsheet) - 1u)).rgb;
}

fn getTerrainMix(texCoord: vec2<f32>, uvDx: vec2<f32>, uvDy: vec2<f32>) -> Terrain {
    let scaling: vec2<f32> = fract(texCoord * MAP_SIZE + vec2<f32>(0.5, 0.5));
    let localTexCoord: vec2<f32> = fract(texCoord * MAP_SIZE / TERRAIN_TILE_SIZE);
    let localDx: vec2<f32> = uvDx / TERRAIN_TILE_SIZE;
    let localDy: vec2<f32> = uvDy / TERRAIN_TILE_SIZE;

    let layerlu: i32 = getTerrainLayer(vec2<f32>(-1.0, -1.0), texCoord);
    let layerld: i32 = getTerrainLayer(vec2<f32>(-1.0, 1.0), texCoord);
    let layerru: i32 = getTerrainLayer(vec2<f32>(1.0, -1.0), texCoord);
    let layerrd: i32 = getTerrainLayer(vec2<f32>(1.0, 1.0), texCoord);

    let colourlu: vec4<f32> = textureSampleGrad(textureTerrainsheet, textureTerrainsheetSampler, localTexCoord, layerlu, localDx, localDy);
    let colourld: vec4<f32> = textureSampleGrad(textureTerrainsheet, textureTerrainsheetSampler, localTexCoord, layerld, localDx, localDy);
    let colourru: vec4<f32> = textureSampleGrad(textureTerrainsheet, textureTerrainsheetSampler, localTexCoord, layerru, localDx, localDy);
    let colourrd: vec4<f32> = textureSampleGrad(textureTerrainsheet, textureTerrainsheetSampler, localTexCoord, layerrd, localDx, localDy);

    let colour: vec4<f32> = mix(mix(colourlu, colourru, scaling.x), mix(colourld, colourrd, scaling.x), scaling.y);
    let mean: vec3<f32> = mix(mix(getTerrainMean(layerlu), getTerrainMean(layerru), scaling.x), mix(getTerrainMean(layerld), getTerrainMean(layerrd), scaling.x), scaling.y);

    let terrainBackground: vec3<f32> = textureSample(textureColormap, textureColormapSampler, texCoord).rgb;
    let terrainColour: vec3<f32> = (colour.rgb * 2.0 + terrainBackground) / 3.0;
    return Terrain(vec4<f32>(terrainColour, colour.a), (dot(mean, GREYIFY) * 2.0 + COLORMAP_LAND_MEAN_GREY) / 3.0);
}

fn isSelected(province: u32) -> bool {
    return province == provinceId(pack4x8unorm(uniforms.colorProvinceSelected));
}

fn applyHighlight(color: vec3<f32>, borders: Borders, ownWeight: f32, otherWeight: f32) -> vec3<f32> {
    let own = f32(loadData(borders.own) >> 31u) * ownWeight;
    let other = f32(loadData(borders.other) >> 31u) * otherWeight;
    return mix(color, HIGHLIGHT_COLOR, HIGHLIGHT_STRENGTH * (own + other));
}

fn getPoliticalColour(colour: vec4<f32>) -> vec4<f32> {
    return vec4<f32>(pow(colour.rgb, vec3<f32>(POLITICAL_GAMMA)), colour.a);
}

fn applyStripes(political: vec3<f32>, province: u32, texCoord: vec2<f32>, uvDx: vec2<f32>, uvDy: vec2<f32>) -> vec3<f32> {
    let stripeColor: vec4<f32> = getPoliticalColour(textureLoad(textureProvincesStripes, provinceKey(province), 0));
    if (stripeColor.a == 0.0) {
        return political;
    }
    let stripeCoord: vec2<f32> = fract(texCoord * STRIPES_SCALE);
    let stripeFactor: f32 = textureSampleGrad(textureStripes, textureStripesSampler, stripeCoord, uvDx / MAP_SIZE * STRIPES_SCALE, uvDy / MAP_SIZE * STRIPES_SCALE).a;
    return clamp(mix(political, stripeColor.rgb, stripeFactor), vec3<f32>(0.0), vec3<f32>(1.0));
}

fn getPoliticalClose(province: u32, colorMapMode: vec4<f32>, terrain: vec3<f32>, grey: f32, texCoord: vec2<f32>, uvDx: vec2<f32>, uvDy: vec2<f32>) -> vec3<f32> {
    var political: vec3<f32> = colorMapMode.rgb;

    if (uniforms.showTerrain == 1.0) {
        political = terrain;
    }

    if (isSelected(province)) {
        political += vec3<f32>(0.20);
        political = clamp(political, vec3<f32>(0.0), vec3<f32>(1.0));
        political *= 1.3;
        political = mix(political, vec3<f32>(grey), 0.5);
    }

    return applyStripes(political, province, texCoord, uvDx, uvDy);
}

fn getLandClose(borders: Borders, ownMapMode: vec4<f32>, otherMapMode: vec4<f32>, ownWeight: f32, otherWeight: f32, texCoord: vec2<f32>, pixel: f32, uvDx: vec2<f32>, uvDy: vec2<f32>) -> vec3<f32> {
    let terrain: Terrain = getTerrainMix(texCoord, uvDx, uvDy);
    let grey: f32 = dot(terrain.colour.rgb, GREYIFY);

    var political: vec3<f32> = getPoliticalClose(borders.own, ownMapMode, terrain.colour.rgb, grey, texCoord, uvDx, uvDy) * ownWeight;
    if (otherWeight > 0.0) {
        political += getPoliticalClose(borders.other, otherMapMode, terrain.colour.rgb, grey, texCoord, uvDx, uvDy) * otherWeight;
    }
    political /= ownWeight + otherWeight;

    let provinceBorderWeight: f32 = PROVINCE_BORDER_OPACITY * (1.0 - smoothstep(PROVINCE_BORDER_ZOOM_FULL, PROVINCE_BORDER_ZOOM_NONE, uniforms.zoom));
    political = mix(political, PROVINCE_BORDER_COLOR, lineCoverage(borders.provinceDistance, PROVINCE_HALF_WIDTH, pixel) * provinceBorderWeight);
    political = mix(political, REGION_BORDER_COLOR, lineCoverage(borders.regionDistance, REGION_HALF_WIDTH, pixel));
    political = mix(political, COUNTRY_BORDER_COLOR, lineCoverage(borders.countryDistance, countryHalfWidth(pixel), pixel));

    if (uniforms.showTerrain == 1.0) {
        return political;
    }
    let relief: f32 = pow(grey / terrain.meanGrey, TERRAIN_RELIEF);
    return mix(political, vec3<f32>(dot(political, GREYIFY)), POLITICAL_DESATURATION) * relief;
}

fn getPoliticalFar(province: u32, colorMapMode: vec4<f32>, terrain: vec4<f32>, overlayColor: vec4<f32>, texCoord: vec2<f32>, uvDx: vec2<f32>, uvDy: vec2<f32>) -> vec3<f32> {
    var political: vec4<f32> = colorMapMode;

    if (uniforms.showTerrain == 1.0) {
        political = terrain;
    }

    if (isSelected(province)) {
        political = vec4<f32>(political.rgb + vec3<f32>(0.20), political.a);
        political = vec4<f32>(clamp(political.rgb, vec3<f32>(0.0), vec3<f32>(1.0)), political.a);
        political = vec4<f32>(political.rgb * 1.3, political.a);
        let grey: f32 = dot(political.rgb, GREYIFY);
        political = vec4<f32>(mix(political.rgb, vec3<f32>(grey), 0.5), political.a);
    }

    political = vec4<f32>(applyStripes(political.rgb, province, texCoord, uvDx, uvDy), political.a);

    var finalPolitical: vec3<f32>;
    if (overlayColor.r < 0.5) {
        finalPolitical = 2.0 * overlayColor.rgb * political.rgb;
    } else {
        finalPolitical = vec3<f32>(1.0) - 2.0 * (vec3<f32>(1.0) - overlayColor.rgb) * (vec3<f32>(1.0) - political.rgb);
    }

    let grey: f32 = dot(colorMapMode.rgb, GREYIFY);
    return mix(finalPolitical, vec3<f32>(grey), POLITICAL_DESATURATION);
}

fn getLandFar(borders: Borders, ownMapMode: vec4<f32>, otherMapMode: vec4<f32>, ownWeight: f32, otherWeight: f32, texCoord: vec2<f32>, uvDx: vec2<f32>, uvDy: vec2<f32>) -> vec3<f32> {
    var terrain: vec4<f32> = vec4<f32>(0.0);
    if (uniforms.showTerrain == 1.0) {
        terrain = getTerrainMix(texCoord, uvDx, uvDy).colour;
    }
    let overlayColor: vec4<f32> = getOverlay(texCoord);

    var color: vec3<f32> = getPoliticalFar(borders.own, ownMapMode, terrain, overlayColor, texCoord, uvDx, uvDy) * ownWeight;
    if (otherWeight > 0.0) {
        color += getPoliticalFar(borders.other, otherMapMode, terrain, overlayColor, texCoord, uvDx, uvDy) * otherWeight;
    }
    return color / (ownWeight + otherWeight);
}

fn frontColor(tone: u32) -> vec3<f32> {
    if (tone == 1u) {
        return FRONT_PLAYER_COLOR;
    }
    if (tone == 2u) {
        return FRONT_ENEMY_COLOR;
    }
    return FRONT_NEUTRAL_COLOR;
}

fn applyFront(color: vec3<f32>, borders: Borders, halfWidth: f32, pixel: f32) -> vec3<f32> {
    if (borders.frontDistance >= NO_BORDER) {
        return color;
    }
    let outlined = mix(color, FRONT_OUTLINE_COLOR, lineCoverage(borders.frontDistance, halfWidth + FRONT_OUTLINE_PIXELS * pixel, pixel));
    return mix(outlined, frontColor(borders.frontTone), lineCoverage(borders.frontDistance, halfWidth, pixel));
}

fn applySeaZone(water: vec3<f32>, own: vec4<f32>, other: vec4<f32>, coverage: f32) -> vec3<f32> {
    let ownSea: f32 = coverage * step(SEA_ZONE_ALPHA, own.a) * (1.0 - step(LAND_ALPHA, own.a));
    let otherSea: f32 = (1.0 - coverage) * step(SEA_ZONE_ALPHA, other.a) * (1.0 - step(LAND_ALPHA, other.a));
    let weight: f32 = ownSea + otherSea;
    if (weight == 0.0) {
        return water;
    }
    return mix(water, (own.rgb * ownSea + other.rgb * otherSea) / weight, SEA_ZONE_STRENGTH);
}

fn applyGamma(color: vec3<f32>) -> vec3<f32> {
    return pow(max(color, vec3<f32>(0.0)), vec3<f32>(DISPLAY_GAMMA));
}

@fragment
fn fs_main(input: VertexOutput) -> @location(0) vec4<f32> {
    let uv: vec2<f32> = input.texCoord * MAP_SIZE;
    let uvDx: vec2<f32> = dpdx(uv);
    let uvDy: vec2<f32> = dpdy(uv);
    let pixel: f32 = length(uvDx);
    let closeWeight: f32 = 1.0 - smoothstep(CLOSE_ZOOM_FULL, CLOSE_ZOOM_NONE, uniforms.zoom);

    let frontHalfWidth: f32 = clamp(FRONT_PIXEL_HALF_WIDTH * pixel, FRONT_MIN_HALF_WIDTH, FRONT_MAX_HALF_WIDTH);
    let borders: Borders = findBorders(uv, select(0.0, countryHalfWidth(pixel) + 0.5 * pixel, closeWeight > 0.0), frontHalfWidth, pixel);
    let coverage: f32 = clamp(0.5 + borders.ownDistance / pixel, 0.0, 1.0);
    let ownMapMode: vec4<f32> = getPoliticalColour(textureLoad(textureMapMode, provinceKey(borders.own), 0));
    let otherMapMode: vec4<f32> = getPoliticalColour(textureLoad(textureMapMode, provinceKey(borders.other), 0));
    let ownWeight: f32 = coverage * step(LAND_ALPHA, ownMapMode.a);
    let otherWeight: f32 = (1.0 - coverage) * step(LAND_ALPHA, otherMapMode.a);
    let landWeight: f32 = ownWeight + otherWeight;

    var landClose: vec3<f32> = vec3<f32>(0.0);
    var landFar: vec3<f32> = vec3<f32>(0.0);
    if (landWeight > 0.0) {
        if (closeWeight > 0.0) {
            landClose = getLandClose(borders, ownMapMode, otherMapMode, ownWeight, otherWeight, input.texCoord, pixel, uvDx, uvDy);
        }
        if (closeWeight < 1.0) {
            landFar = getLandFar(borders, ownMapMode, otherMapMode, ownWeight, otherWeight, input.texCoord, uvDx, uvDy);
        }
    }
    var waterClose: vec3<f32> = vec3<f32>(0.0);
    var waterFar: vec3<f32> = vec3<f32>(0.0);
    if (landWeight < 1.0) {
        if (closeWeight > 0.0) {
            waterClose = getWaterClose(input.texCoord);
        }
        if (closeWeight < 1.0) {
            waterFar = getWaterFar(input.texCoord).rgb;
        }
    }

    let land: vec3<f32> = mix(landFar, landClose, closeWeight);
    let water: vec3<f32> = applySeaZone(mix(waterFar, waterClose, closeWeight), ownMapMode, otherMapMode, coverage);
    var fragColor: vec3<f32> = mix(water, land, landWeight);
    fragColor = applyHighlight(fragColor, borders, ownWeight, otherWeight);
    fragColor = applyFront(fragColor, borders, frontHalfWidth, pixel);
    fragColor = applyGamma(fragColor);
    return vec4<f32>(fragColor, 1.0);
}
