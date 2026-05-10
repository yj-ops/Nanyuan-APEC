import * as THREE from 'three';

export const EARTH_RADIUS = 100;

/**
 * 经纬度（度）→ 单位球面上的三维坐标。
 * 经度 0°、纬度 0° 对应 (1,0,0)；北极 (0,1,0)。
 */
export function latLngToVec3(lat: number, lng: number, radius = 1): THREE.Vector3 {
  const phi = (90 - lat) * Math.PI / 180; // 极角，从北极
  const theta = (lng + 180) * Math.PI / 180; // 方位角
  const x = -radius * Math.sin(phi) * Math.cos(theta);
  const z = radius * Math.sin(phi) * Math.sin(theta);
  const y = radius * Math.cos(phi);
  return new THREE.Vector3(x, y, z);
}

/**
 * 大圆航线采样：从 a 到 b，沿球面短弧均匀采样
 */
export function greatCircle(
  a: { lat: number; lng: number },
  b: { lat: number; lng: number },
  segments = 64
): THREE.Vector3[] {
  const aVec = latLngToVec3(a.lat, a.lng, 1);
  const bVec = latLngToVec3(b.lat, b.lng, 1);
  const omega = Math.acos(THREE.MathUtils.clamp(aVec.dot(bVec), -1, 1));
  const sinOmega = Math.sin(omega);
  const points: THREE.Vector3[] = [];
  if (sinOmega < 1e-6) {
    points.push(aVec.clone());
    points.push(bVec.clone());
    return points;
  }
  for (let i = 0; i <= segments; i++) {
    const t = i / segments;
    const sa = Math.sin((1 - t) * omega) / sinOmega;
    const sb = Math.sin(t * omega) / sinOmega;
    points.push(aVec.clone().multiplyScalar(sa).add(bVec.clone().multiplyScalar(sb)));
  }
  return points;
}

/**
 * 抬升：单位球面点按 t∈[0,1] 抛物线抬高
 */
export function liftPoint(unitPt: THREE.Vector3, t: number, baseRadius: number, maxLift: number): THREE.Vector3 {
  const r = baseRadius + maxLift * 4 * t * (1 - t);
  return unitPt.clone().multiplyScalar(r);
}

/**
 * 生成抬升后的航线点
 */
export function arcPoints(
  a: { lat: number; lng: number },
  b: { lat: number; lng: number },
  baseRadius: number,
  maxLift: number,
  segments = 96
): THREE.Vector3[] {
  const unit = greatCircle(a, b, segments);
  return unit.map((p, i) => liftPoint(p, i / (unit.length - 1), baseRadius, maxLift));
}
