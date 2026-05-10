import * as THREE from 'three';
import { EARTH_RADIUS, latLngToVec3 } from './geo';

export interface EarthPoi {
  id: number;
  code: string;
  lat: number;
  lng: number;
  name: string;
  iconEmoji?: string;
  themeColor?: string;
  category: 'apec' | 'nanyuan';
}

const TEX_BASE = 'https://unpkg.com/three-globe@2.31.1/example/img';
const TEX_EARTH = `${TEX_BASE}/earth-blue-marble.jpg`;
const TEX_TOPO  = `${TEX_BASE}/earth-topology.png`;
const TEX_CLOUD = `${TEX_BASE}/earth-water.png`;

/**
 * 真实贴图三维地球
 * - blue-marble 8K 卫星贴图（公开 CDN）
 * - topology 法线贴图，地形起伏
 * - 大气 fresnel 辉光
 * - 极光环（南北极各一）
 * - POI 标记（呼吸光圈 + 顶部小光柱）
 */
export class EarthScene {
  public group: THREE.Group;
  private earth: THREE.Mesh;
  private atmosphere: THREE.Mesh;
  private auroraN!: THREE.Mesh;
  private auroraS!: THREE.Mesh;
  private markers: THREE.Group;
  private markerObjs: Map<number, THREE.Group> = new Map();
  private timeAccum = 0;
  private auroraMat!: THREE.ShaderMaterial;

  constructor() {
    this.group = new THREE.Group();

    this.earth = this.buildEarth();
    this.atmosphere = this.buildAtmosphere();
    this.markers = new THREE.Group();
    const auroraN = this.buildAurora(true);
    const auroraS = this.buildAurora(false);
    this.auroraN = auroraN;
    this.auroraS = auroraS;

    this.group.add(this.earth);
    this.group.add(this.atmosphere);
    this.group.add(this.auroraN);
    this.group.add(this.auroraS);
    this.group.add(this.markers);

    // 地球场景独立光照
    const sun = new THREE.DirectionalLight(0xffffff, 1.6);
    sun.position.set(400, 200, 300);
    this.group.add(sun);
    this.group.add(new THREE.AmbientLight(0x394a66, 0.55));
  }

  setPois(pois: EarthPoi[]) {
    this.markers.clear();
    this.markerObjs.clear();
    for (const p of pois) {
      const marker = this.makeMarker(p);
      this.markers.add(marker);
      this.markerObjs.set(p.id, marker);
    }
  }

  pickPoi(raycaster: THREE.Raycaster): { id: number; code: string } | null {
    const hits = raycaster.intersectObjects(this.markers.children, true);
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

  getMarkerPosition(id: number): THREE.Vector3 | null {
    const m = this.markerObjs.get(id);
    return m ? m.position.clone() : null;
  }

  update(delta: number) {
    this.timeAccum += delta;
    // 地球缓慢自转
    this.earth.rotation.y += delta * 0.025;
    this.markers.rotation.y += delta * 0.025;
    this.auroraN.rotation.y += delta * 0.04;
    this.auroraS.rotation.y -= delta * 0.04;
    if (this.auroraMat) this.auroraMat.uniforms.uTime.value = this.timeAccum;

    const breath = 1 + Math.sin(this.timeAccum * 2) * 0.12;
    for (const m of this.markers.children) {
      const ring = m.children.find(c => c.userData.isRing) as THREE.Mesh | undefined;
      if (ring) ring.scale.setScalar(breath);
    }
  }

  private buildEarth(): THREE.Mesh {
    const geo = new THREE.SphereGeometry(EARTH_RADIUS, 96, 96);
    const loader = new THREE.TextureLoader();
    loader.crossOrigin = 'anonymous';

    const map = loader.load(TEX_EARTH, t => {
      t.colorSpace = THREE.SRGBColorSpace;
      t.anisotropy = 8;
    });
    const bump = loader.load(TEX_TOPO);
    const spec = loader.load(TEX_CLOUD);

    const mat = new THREE.MeshPhongMaterial({
      map,
      bumpMap: bump,
      bumpScale: 0.6,
      specularMap: spec,
      specular: new THREE.Color(0x223344),
      shininess: 12
    });
    return new THREE.Mesh(geo, mat);
  }

  private buildAtmosphere(): THREE.Mesh {
    const geo = new THREE.SphereGeometry(EARTH_RADIUS * 1.015, 64, 64);
    const mat = new THREE.ShaderMaterial({
      uniforms: { glowColor: { value: new THREE.Color(0x60a8ff) } },
      vertexShader: `
        varying vec3 vNormal;
        varying vec3 vPos;
        void main() {
          vNormal = normalize(normalMatrix * normal);
          vec4 mv = modelViewMatrix * vec4(position, 1.0);
          vPos = mv.xyz;
          gl_Position = projectionMatrix * mv;
        }
      `,
      fragmentShader: `
        varying vec3 vNormal;
        varying vec3 vPos;
        uniform vec3 glowColor;
        void main() {
          vec3 viewDir = normalize(-vPos);
          float fres = pow(1.0 - max(dot(vNormal, viewDir), 0.0), 4.5);
          gl_FragColor = vec4(glowColor, fres * 0.25);
        }
      `,
      transparent: true,
      blending: THREE.AdditiveBlending,
      side: THREE.BackSide,
      depthWrite: false
    });
    return new THREE.Mesh(geo, mat);
  }

  /** 极光环：北/南极各一道，绿→紫色飘动 */
  private buildAurora(north: boolean): THREE.Mesh {
    const geo = new THREE.RingGeometry(EARTH_RADIUS * 0.3, EARTH_RADIUS * 0.5, 96, 1);
    const mat = new THREE.ShaderMaterial({
      uniforms: {
        uTime: { value: 0 },
        uColorA: { value: new THREE.Color(0x2effa3) },
        uColorB: { value: new THREE.Color(0xa040ff) }
      },
      vertexShader: `
        varying vec2 vUv;
        varying float vR;
        void main() {
          vUv = uv;
          vR = length(position.xy);
          gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.0);
        }
      `,
      fragmentShader: `
        varying vec2 vUv;
        varying float vR;
        uniform float uTime;
        uniform vec3 uColorA;
        uniform vec3 uColorB;
        void main() {
          float ang = atan(vUv.y - 0.5, vUv.x - 0.5);
          float wave = sin(ang * 8.0 + uTime * 1.4) * 0.5 + 0.5;
          float radial = smoothstep(0.0, 0.2, vUv.x) * smoothstep(1.0, 0.8, vUv.x);
          vec3 col = mix(uColorA, uColorB, wave);
          float alpha = radial * (0.16 + 0.08 * wave);
          gl_FragColor = vec4(col, alpha);
        }
      `,
      transparent: true,
      blending: THREE.AdditiveBlending,
      side: THREE.DoubleSide,
      depthWrite: false
    });
    this.auroraMat = mat;
    const m = new THREE.Mesh(geo, mat);
    // 平行于赤道平面但抬到南北极
    m.rotation.x = Math.PI / 2;
    m.position.y = north ? EARTH_RADIUS * 0.86 : -EARTH_RADIUS * 0.86;
    if (!north) m.rotation.x = -Math.PI / 2;
    return m;
  }

  private makeMarker(p: EarthPoi): THREE.Group {
    const g = new THREE.Group();
    const pos = latLngToVec3(Number(p.lat), Number(p.lng), EARTH_RADIUS * 1.005);
    g.position.copy(pos);
    g.userData = { id: p.id, code: p.code };

    const isHub = p.category === 'nanyuan' || p.code === 'APEC-CN';
    const color = new THREE.Color(p.themeColor || (isHub ? '#FFD76B' : '#F7B500'));
    const size = isHub ? 2.6 : 1.6;

    const ball = new THREE.Mesh(
      new THREE.SphereGeometry(size, 16, 16),
      new THREE.MeshBasicMaterial({ color })
    );
    g.add(ball);

    const ring = new THREE.Mesh(
      new THREE.RingGeometry(size * 1.5, size * 2.1, 32),
      new THREE.MeshBasicMaterial({
        color,
        transparent: true,
        opacity: 0.55,
        side: THREE.DoubleSide,
        blending: THREE.AdditiveBlending,
        depthWrite: false
      })
    );
    ring.userData.isRing = true;
    ring.lookAt(new THREE.Vector3(0, 0, 0));
    g.add(ring);

    if (isHub) {
      const pillar = new THREE.Mesh(
        new THREE.CylinderGeometry(0.3, 1.0, 10, 8, 1, true),
        new THREE.MeshBasicMaterial({
          color,
          transparent: true,
          opacity: 0.85,
          blending: THREE.AdditiveBlending,
          side: THREE.DoubleSide
        })
      );
      const up = new THREE.Vector3(0, 1, 0);
      const axis = pos.clone().normalize();
      const quat = new THREE.Quaternion().setFromUnitVectors(up, axis);
      pillar.quaternion.copy(quat);
      pillar.position.copy(axis.clone().multiplyScalar(5));
      g.add(pillar);
    }

    return g;
  }

  setTheme(theme: 'dark' | 'light') {
    const atmoMat = this.atmosphere.material as THREE.ShaderMaterial;
    atmoMat.uniforms.glowColor.value.set(theme === 'dark' ? 0x60a8ff : 0x88c0e8);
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
