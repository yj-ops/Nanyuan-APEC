<template>
  <div class="p-2 site-config-page">
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar-left">
        <el-select v-model="currentStreetId" class="street-select" placeholder="选择街道" @change="loadConfig">
          <el-option
            v-for="street in streets"
            :key="street.id"
            :label="`${street.streetName}（${street.streetCode}）`"
            :value="street.id"
          />
        </el-select>
        <el-tag :type="publishTagType" round>{{ publishText }}</el-tag>
      </div>
      <div class="toolbar-actions">
        <el-button icon="Refresh" :loading="loading" @click="loadConfig">刷新</el-button>
        <el-button type="primary" icon="DocumentChecked" :loading="saving" @click="saveDraft">保存草稿</el-button>
        <el-button type="success" icon="Promotion" :loading="publishing" @click="publishConfig">发布</el-button>
        <el-button type="warning" icon="CircleClose" :loading="publishing" @click="offlineConfig">下架</el-button>
      </div>
    </el-card>

    <el-form ref="formRef" v-loading="loading" :model="form" :rules="rules" label-position="top">
      <el-row :gutter="12">
        <el-col :xs="24" :lg="12">
          <el-card shadow="never" class="config-card">
            <template #header><strong>基础信息</strong></template>
            <el-form-item label="站点中文名" prop="siteNameZh">
              <el-input v-model="form.siteNameZh" placeholder="请输入站点中文名" />
            </el-form-item>
            <el-form-item label="站点英文名" prop="siteNameEn">
              <el-input v-model="form.siteNameEn" placeholder="请输入站点英文名" />
            </el-form-item>
            <el-form-item label="站点口号" prop="siteSlogan">
              <el-input v-model="form.siteSlogan" placeholder="请输入站点口号" />
            </el-form-item>
            <el-form-item label="Logo 地址" prop="logoUrl">
              <el-input v-model="form.logoUrl" placeholder="https:// 或 /upload/..." />
            </el-form-item>
            <el-form-item label="Favicon 地址" prop="faviconUrl">
              <el-input v-model="form.faviconUrl" placeholder="https:// 或 /favicon.ico" />
            </el-form-item>
          </el-card>
        </el-col>

        <el-col :xs="24" :lg="12">
          <el-card shadow="never" class="config-card">
            <template #header><strong>首页内容</strong></template>
            <el-form-item label="首页标题" prop="homeTitle">
              <el-input v-model="form.homeTitle" placeholder="请输入首页标题" />
            </el-form-item>
            <el-form-item label="首页副标题" prop="homeSubtitle">
              <el-input v-model="form.homeSubtitle" placeholder="请输入首页副标题" />
            </el-form-item>
            <el-form-item label="首页介绍" prop="homeIntro">
              <el-input v-model="form.homeIntro" type="textarea" :rows="5" placeholder="请输入首页介绍" />
            </el-form-item>
          </el-card>
        </el-col>

        <el-col :xs="24" :lg="12">
          <el-card shadow="never" class="config-card">
            <template #header><strong>分享信息</strong></template>
            <el-form-item label="分享标题" prop="shareTitle">
              <el-input v-model="form.shareTitle" placeholder="请输入分享标题" />
            </el-form-item>
            <el-form-item label="分享描述" prop="shareDesc">
              <el-input v-model="form.shareDesc" type="textarea" :rows="4" placeholder="请输入分享描述" />
            </el-form-item>
            <el-form-item label="分享图地址" prop="shareImage">
              <el-input v-model="form.shareImage" placeholder="https:// 或 /upload/..." />
            </el-form-item>
          </el-card>
        </el-col>

        <el-col :xs="24" :lg="12">
          <el-card shadow="never" class="config-card">
            <template #header><strong>地图与主题</strong></template>
            <el-form-item label="默认主题" prop="defaultTheme">
              <el-select v-model="form.defaultTheme" class="w-full">
                <el-option label="Liquid Light" value="liquid-light" />
                <el-option label="Liquid Dark" value="liquid-dark" />
                <el-option label="深色" value="dark" />
                <el-option label="浅色" value="light" />
              </el-select>
            </el-form-item>
            <el-row :gutter="10">
              <el-col :span="8">
                <el-form-item label="默认经度" prop="defaultLng">
                  <el-input-number v-model="form.defaultLng" class="w-full" :precision="6" :step="0.0001" controls-position="right" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="默认纬度" prop="defaultLat">
                  <el-input-number v-model="form.defaultLat" class="w-full" :precision="6" :step="0.0001" controls-position="right" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="缩放" prop="defaultZoom">
                  <el-input-number v-model="form.defaultZoom" class="w-full" :precision="2" :min="1" :max="22" controls-position="right" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="主题配置 JSON" prop="themeConfig">
              <el-input v-model="form.themeConfig" type="textarea" :rows="4" placeholder='{"primaryColor":"#2BB6A6"}' />
            </el-form-item>
            <el-form-item label="前台开关">
              <el-checkbox v-model="enableThemeSwitch">允许切换主题</el-checkbox>
              <el-checkbox v-model="enableLanguageSwitch">允许切换语言</el-checkbox>
            </el-form-item>
          </el-card>
        </el-col>

        <el-col :xs="24">
          <el-card shadow="never" class="config-card">
            <template #header><strong>页脚与状态</strong></template>
            <el-row :gutter="12">
              <el-col :xs="24" :md="8">
                <el-form-item label="页脚文字" prop="footerText">
                  <el-input v-model="form.footerText" placeholder="请输入页脚文字" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="8">
                <el-form-item label="备案信息" prop="icpText">
                  <el-input v-model="form.icpText" placeholder="请输入备案信息" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="4">
                <el-form-item label="站点状态" prop="status">
                  <el-switch v-model="enabled" active-text="启用" inactive-text="停用" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="4">
                <el-form-item label="发布时间">
                  <el-input :model-value="form.publishedTime || '-'" disabled />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>

<script setup name="ContentConfig" lang="ts">
import { listManageableStreet } from '@/api/content/street';
import { CmsStreetVO } from '@/api/content/street/types';
import { getSiteConfig, offlineSiteConfig, publishSiteConfig, saveSiteConfigDraft } from '@/api/content/siteConfig';
import { CmsSiteConfigForm, CmsSiteConfigVO } from '@/api/content/siteConfig/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const streets = ref<CmsStreetVO[]>([]);
const currentStreetId = ref<string | number>();
const loading = ref(false);
const saving = ref(false);
const publishing = ref(false);
const formRef = ref<ElFormInstance>();

const initForm = (): CmsSiteConfigForm & Pick<CmsSiteConfigVO, 'publishStatus' | 'publishedTime' | 'streetCode' | 'streetName'> => ({
  id: undefined,
  streetId: '',
  streetCode: '',
  streetName: '',
  siteNameZh: '',
  siteNameEn: '',
  siteSlogan: '',
  homeTitle: '',
  homeSubtitle: '',
  homeIntro: '',
  logoUrl: '',
  faviconUrl: '',
  shareTitle: '',
  shareDesc: '',
  shareImage: '',
  defaultTheme: 'liquid-light',
  themeConfig: '',
  defaultLng: 114.062,
  defaultLat: 22.5405,
  defaultZoom: 14,
  enableThemeSwitch: 1,
  enableLanguageSwitch: 0,
  footerText: '智慧街区数字导览平台',
  icpText: '',
  status: 1,
  publishStatus: 'draft',
  publishedTime: '',
  remark: ''
});

const form = reactive(initForm());

const rules: ElFormRules = {
  siteNameZh: [{ required: true, message: '请输入站点中文名', trigger: 'blur' }]
};

const enabled = computed({
  get: () => form.status === 1,
  set: (value: boolean) => {
    form.status = value ? 1 : 0;
  }
});

const enableThemeSwitch = computed({
  get: () => form.enableThemeSwitch === 1,
  set: (value: boolean) => {
    form.enableThemeSwitch = value ? 1 : 0;
  }
});

const enableLanguageSwitch = computed({
  get: () => form.enableLanguageSwitch === 1,
  set: (value: boolean) => {
    form.enableLanguageSwitch = value ? 1 : 0;
  }
});

const publishText = computed(() => {
  const map: Record<string, string> = {
    draft: '草稿',
    published: '已发布',
    offline: '已下架'
  };
  return map[form.publishStatus || 'draft'] || '草稿';
});

const publishTagType = computed(() => {
  if (form.publishStatus === 'published') return 'success';
  if (form.publishStatus === 'offline') return 'warning';
  return 'info';
});

const loadStreets = async () => {
  const res = await listManageableStreet();
  streets.value = res.data || [];
  if (!currentStreetId.value && streets.value.length) {
    currentStreetId.value = streets.value[0].id;
  }
};

const loadConfig = async () => {
  if (!currentStreetId.value) return;
  loading.value = true;
  try {
    const res = await getSiteConfig(currentStreetId.value);
    Object.assign(form, initForm(), res.data);
  } finally {
    loading.value = false;
  }
};

const validateThemeConfig = () => {
  if (!form.themeConfig?.trim()) return true;
  try {
    JSON.parse(form.themeConfig);
    return true;
  } catch {
    proxy?.$modal.msgError('主题配置 JSON 格式不正确');
    return false;
  }
};

const saveDraft = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid || !validateThemeConfig()) return;
    saving.value = true;
    try {
      await saveSiteConfigDraft(form);
      proxy?.$modal.msgSuccess('草稿已保存');
      await loadConfig();
    } finally {
      saving.value = false;
    }
  });
};

const publishConfig = async () => {
  if (!currentStreetId.value) return;
  await proxy?.$modal.confirm('发布后前台将读取当前配置，确定发布吗？');
  publishing.value = true;
  try {
    await publishSiteConfig(currentStreetId.value);
    proxy?.$modal.msgSuccess('发布成功');
    await loadConfig();
  } finally {
    publishing.value = false;
  }
};

const offlineConfig = async () => {
  if (!currentStreetId.value) return;
  await proxy?.$modal.confirm('下架后该街道公开站点配置将不可访问，确定下架吗？');
  publishing.value = true;
  try {
    await offlineSiteConfig(currentStreetId.value);
    proxy?.$modal.msgSuccess('已下架');
    await loadConfig();
  } finally {
    publishing.value = false;
  }
};

onMounted(async () => {
  await loadStreets();
  await loadConfig();
});
</script>

<style scoped>
.site-config-page {
  padding-bottom: 24px;
}

.toolbar-card {
  margin-bottom: 12px;
}

.toolbar-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.toolbar-left,
.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.street-select {
  width: 300px;
}

.config-card {
  margin-bottom: 12px;
  border-radius: 8px;
}

.config-card :deep(.el-card__header) {
  padding: 12px 16px;
}

.config-card :deep(.el-card__body) {
  padding: 16px;
}

@media (max-width: 768px) {
  .toolbar-card :deep(.el-card__body),
  .toolbar-left,
  .toolbar-actions {
    align-items: stretch;
    flex-direction: column;
  }

  .street-select,
  .toolbar-actions .el-button {
    width: 100%;
  }
}
</style>
