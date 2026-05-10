import * as THREE from 'three';
import gsap from 'gsap';
import { arcPoints, EARTH_RADIUS } from './geo';

export interface FlightParams {
  from: { lat: number; lng: number };
  to: { lat: number; lng: number };
  duration?: number;  // ms
  maxLift?: number;   // 抛物线最高抬升（单位与地球半径同）
  onComplete?: () => void;
}

/**
 * 卡通飞机沿大圆大弧飞行；
 * 航线先画成一条淡金色曲线，飞机沿线飞行，留下逐渐消散的尾迹
 */
export class FlightAnim {
  public group: THREE.Group;
  private curve: THREE.CatmullRomCurve3 | null = null;
  private line: THREE.Line | null = null;
  private aircraft: THREE.Group | null = null;
  private tween: gsap.core.Tween | null = null;

  constructor() {
    this.group = new THREE.Group();
  }

  fly(params: FlightParams) {
    this.clear();

    const pts = arcPoints(params.from, params.to, EARTH_RADIUS, params.maxLift ?? 22, 96);
    this.curve = new THREE.CatmullRomCurve3(pts);

    // 航线
    const lineGeo = new THREE.BufferGeometry().setFromPoints(this.curve.getSpacedPoints(120));
    const lineMat = new THREE.LineBasicMaterial({
      color: 0xf7b500,
      transparent: true,
      opacity: 0.75
    });
    this.line = new THREE.Line(lineGeo, lineMat);
    this.group.add(this.line);

    // 飞机
    this.aircraft = this.makeAircraft();
    this.group.add(this.aircraft);

    // tween
    const progress = { t: 0 };
    this.tween = gsap.to(progress, {
      t: 1,
      duration: (params.duration ?? 4500) / 1000,
      ease: 'power2.inOut',
      onUpdate: () => {
        if (!this.curve || !this.aircraft) return;
        const t = progress.t;
        const pos = this.curve.getPointAt(t);
        const next = this.curve.getPointAt(Math.min(t + 0.01, 1));
        this.aircraft.position.copy(pos);
        this.aircraft.lookAt(next);
      },
      onComplete: () => {
        params.onComplete?.();
      }
    });
  }

  clear() {
    if (this.tween) { this.tween.kill(); this.tween = null; }
    if (this.line) {
      this.group.remove(this.line);
      this.line.geometry.dispose();
      (this.line.material as THREE.Material).dispose();
      this.line = null;
    }
    if (this.aircraft) {
      this.group.remove(this.aircraft);
      this.aircraft.traverse((o: any) => {
        o.geometry?.dispose?.();
        o.material?.dispose?.();
      });
      this.aircraft = null;
    }
    this.curve = null;
  }

  private makeAircraft(): THREE.Group {
    const g = new THREE.Group();
    // 机身
    const body = new THREE.Mesh(
      new THREE.CapsuleGeometry(0.9, 4, 4, 8),
      new THREE.MeshStandardMaterial({ color: 0xffd76b, emissive: 0xf7b500, emissiveIntensity: 0.8, roughness: 0.2, metalness: 0.6 })
    );
    body.rotation.z = Math.PI / 2;
    g.add(body);
    // 翼
    const wing = new THREE.Mesh(
      new THREE.BoxGeometry(1.2, 0.2, 5),
      new THREE.MeshStandardMaterial({ color: 0xfff0b5, emissive: 0xffd76b, emissiveIntensity: 0.5 })
    );
    g.add(wing);
    // 尾翼
    const tail = new THREE.Mesh(
      new THREE.BoxGeometry(0.8, 1.4, 0.3),
      new THREE.MeshStandardMaterial({ color: 0xfff0b5 })
    );
    tail.position.set(-2.2, 0.8, 0);
    g.add(tail);
    // 发光球
    const aura = new THREE.Mesh(
      new THREE.SphereGeometry(4, 16, 16),
      new THREE.MeshBasicMaterial({ color: 0xffd76b, transparent: true, opacity: 0.18, blending: THREE.AdditiveBlending, depthWrite: false })
    );
    g.add(aura);
    g.scale.setScalar(1.4);
    return g;
  }

  dispose() {
    this.clear();
  }
}
