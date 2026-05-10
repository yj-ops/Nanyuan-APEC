import * as THREE from 'three';
import { EARTH_RADIUS } from './geo';

/**
 * 星空背景：8000 个随机星点，双主题配色
 */
export class Starfield {
  public group: THREE.Group;
  private particles: THREE.Points;
  private material: THREE.PointsMaterial;

  constructor(count = 8000, radius = 800) {
    this.group = new THREE.Group();
    const geo = new THREE.BufferGeometry();
    const pos: number[] = [];
    for (let i = 0; i < count; i++) {
      const theta = Math.random() * Math.PI * 2;
      const phi = Math.acos(2 * Math.random() - 1);
      const r = radius + Math.random() * 200;
      pos.push(
        r * Math.sin(phi) * Math.cos(theta),
        r * Math.sin(phi) * Math.sin(theta),
        r * Math.cos(phi)
      );
    }
    geo.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    this.material = new THREE.PointsMaterial({
      color: 0xffffff,
      size: 1.2,
      transparent: true,
      opacity: 0.85,
      sizeAttenuation: true
    });
    this.particles = new THREE.Points(geo, this.material);
    this.group.add(this.particles);
  }

  setTheme(theme: 'dark' | 'light') {
    this.material.color.set(theme === 'dark' ? 0xffffff : 0x4a5568);
    this.material.opacity = theme === 'dark' ? 0.85 : 0.5;
  }

  update(delta: number) {
    this.group.rotation.y += delta * 0.01;
  }
}
