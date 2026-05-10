import * as THREE from 'three';

/**
 * 南园街区场景：高德地图平面 + POI 标记
 * - 使用高德静态地图作为底图（真实道路、建筑、河流）
 * - POI 标记从数据库经纬度映射到平面坐标
 * - 地图范围：lng 114.0589-114.0680 / lat 22.5358-22.5441
 * - 平面尺寸：1800m × 1500m（1 单位 = 1 米）
 */

export interface NanyuanPoiMarker {
  id: number;
  code: string;
  name: string;
  lat: number;
  lng: number;
  iconEmoji?: string;
  themeColor?: string;
}

const MAP_BOUNDS = {
  lngMin: 114.0589,
  lngMax: 114.0680,
  latMin: 22.5358,
  latMax: 22.5441
};

const PALETTE = {
  boundary: 0xf7b500
};

export class NanyuanScene {
  public group: THREE.Group;
  public size = { w: 1800, d: 1500 };
  private pillars: THREE.Group;
  private timeAccum = 0;
  private boundaryMat: THREE.LineBasicMaterial | null = null;

  constructor() {
    this.group = new THREE.Group();
    this.group.add(this.buildGround());
    this.group.add(this.buildBoundary());
    this.group.add(this.buildCompass());
    this.group.add(this.buildAmbient());

    this.pillars = new THREE.Group();
    this.group.add(this.pillars);
  }

  private latLngToXZ(lat: number, lng: number): { x: number; z: number } {
    const lngRange = MAP_BOUNDS.lngMax - MAP_BOUNDS.lngMin;
    const latRange = MAP_BOUNDS.latMax - MAP_BOUNDS.latMin;
    const x = ((lng - MAP_BOUNDS.lngMin) / lngRange - 0.5) * this.size.w;
    const z = -((lat - MAP_BOUNDS.latMin) / latRange - 0.5) * this.size.d;
    return { x, z };
  }

  setPoiMarkers(items: NanyuanPoiMarker[]) {
    this.pillars.clear();
    for (const it of items) {
      const { x, z } = this.latLngToXZ(it.lat, it.lng);
      const pillar = this.makePillar(it);
      pillar.position.set(x, 0, z);
      pillar.userData = { ...it };
      this.pillars.add(pillar);
    }
  }

  pickPoi(raycaster: THREE.Raycaster): { id: number; code: string } | null {
    const hits = raycaster.intersectObjects(this.pillars.children, true);
    for (const h of hits) {
      let obj: THREE.Object3D | null = h.object;
      while (obj) {
        if (obj.userData && obj.userData.id) {
          return { id: obj.userData.id, code: obj.userData.code };
        }
        obj = obj.parent;
      }
    }
    return null;
  }

  update(delta: number) {
    this.timeAccum += delta;
    for (const p of this.pillars.children) {
      const breath = 1 + Math.sin(this.timeAccum * 1.6) * 0.08;
      p.scale.setY(breath);
    }
    if (this.boundaryMat) {
      this.boundaryMat.opacity = 0.55 + Math.sin(this.timeAccum * 1.2) * 0.2;
    }
  }

  setTheme(_mode: 'dark' | 'light') {
    // 地图贴图保持原色，不随主题切换
  }

  private buildGround(): THREE.Mesh {
    const texture = new THREE.TextureLoader().load('/nanyuan-map.png');
    texture.colorSpace = THREE.SRGBColorSpace;
    texture.anisotropy = 8;
    const geo = new THREE.PlaneGeometry(this.size.w, this.size.d);
    const mat = new THREE.MeshBasicMaterial({ map: texture });
    const m = new THREE.Mesh(geo, mat);
    m.rotation.x = -Math.PI / 2;
    return m;
  }

  /** 街道边界：金色发光描边 */
  private buildBoundary(): THREE.Group {
    const g = new THREE.Group();
    const halfW = this.size.w / 2;
    const halfD = this.size.d / 2;
    const points = [
      new THREE.Vector3(-halfW, 1, -halfD),
      new THREE.Vector3(halfW, 1, -halfD),
      new THREE.Vector3(halfW, 1, halfD),
      new THREE.Vector3(-halfW, 1, halfD),
      new THREE.Vector3(-halfW, 1, -halfD)
    ];
    const geo = new THREE.BufferGeometry().setFromPoints(points);
    const mat = new THREE.LineBasicMaterial({ color: PALETTE.boundary, transparent: true, opacity: 0.7 });
    this.boundaryMat = mat;
    g.add(new THREE.Line(geo, mat));
    return g;
  }

  /** 北方位指示器 */
  private buildCompass(): THREE.Group {
    const g = new THREE.Group();
    const canvas = document.createElement('canvas');
    canvas.width = 128;
    canvas.height = 128;
    const ctx = canvas.getContext('2d')!;
    ctx.fillStyle = 'rgba(0,0,0,0)';
    ctx.fillRect(0, 0, 128, 128);
    ctx.beginPath();
    ctx.moveTo(64, 16);
    ctx.lineTo(48, 96);
    ctx.lineTo(64, 80);
    ctx.lineTo(80, 96);
    ctx.closePath();
    ctx.fillStyle = '#f7b500';
    ctx.fill();
    ctx.fillStyle = '#fff0b5';
    ctx.font = 'bold 32px sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('N', 64, 124);

    const tex = new THREE.CanvasTexture(canvas);
    const mat = new THREE.MeshBasicMaterial({ map: tex, transparent: true, depthWrite: false });
    const plane = new THREE.Mesh(new THREE.PlaneGeometry(60, 60), mat);
    plane.rotation.x = -Math.PI / 2;
    plane.position.set(-820, 1, -680);
    g.add(plane);
    return g;
  }

  private buildAmbient(): THREE.Group {
    const g = new THREE.Group();
    g.add(new THREE.AmbientLight(0xffffff, 0.85));
    return g;
  }

  private makePillar(it: NanyuanPoiMarker): THREE.Group {
    const g = new THREE.Group();
    const color = new THREE.Color(it.themeColor || '#F7B500');

    const cone = new THREE.Mesh(
      new THREE.ConeGeometry(8, 80, 16, 1, true),
      new THREE.MeshBasicMaterial({
        color,
        transparent: true,
        opacity: 0.55,
        blending: THREE.AdditiveBlending,
        side: THREE.DoubleSide,
        depthWrite: false
      })
    );
    cone.position.y = 40;
    g.add(cone);

    const ball = new THREE.Mesh(
      new THREE.SphereGeometry(3, 16, 16),
      new THREE.MeshBasicMaterial({ color, transparent: true, opacity: 0.95 })
    );
    ball.position.y = 80;
    g.add(ball);

    const ring = new THREE.Mesh(
      new THREE.RingGeometry(6, 9, 32),
      new THREE.MeshBasicMaterial({ color, transparent: true, opacity: 0.5, side: THREE.DoubleSide })
    );
    ring.rotation.x = -Math.PI / 2;
    ring.position.y = 0.5;
    g.add(ring);

    return g;
  }

  dispose() {
    this.group.traverse((obj) => {
      if ((obj as any).geometry) (obj as any).geometry.dispose?.();
      if ((obj as any).material) {
        const m = (obj as any).material;
        if (Array.isArray(m)) m.forEach((mm) => mm.dispose?.());
        else m.dispose?.();
      }
    });
  }
}
