<template>
  <div class="p-2 site-config-page">
    <el-card shadow="hover" class="mb-[12px] helper-card">
      <div class="helper-copy">
        <h2>站点配置</h2>
        <p>这里直接改公开前台会看到的标题、介绍、分享文案和主题开关。不需要理解代码字段，改完点保存即可。</p>
      </div>
      <el-button type="primary" icon="Refresh" :loading="loading" @click="getList">刷新配置</el-button>
    </el-card>

    <el-row :gutter="12">
      <el-col v-for="group in configGroups" :key="group.title" :xs="24" :lg="12">
        <el-card shadow="hover" class="config-card">
          <template #header>
            <div class="card-head">
              <div>
                <strong>{{ group.title }}</strong>
                <p>{{ group.desc }}</p>
              </div>
              <el-tag round>{{ group.tag }}</el-tag>
            </div>
          </template>

          <el-form label-position="top">
            <el-form-item v-for="item in group.items" :key="item.key" :label="item.label">
              <el-switch
                v-if="item.type === 'bool'"
                v-model="draft[item.key]"
                active-text="开启"
                inactive-text="关闭"
                active-value="true"
                inactive-value="false"
              />
              <el-select v-else-if="item.type === 'select'" v-model="draft[item.key]" class="w-full">
                <el-option v-for="option in item.options" :key="option.value" :label="option.label" :value="option.value" />
              </el-select>
              <el-input
                v-else-if="item.type === 'textarea'"
                v-model="draft[item.key]"
                type="textarea"
                :rows="4"
                :placeholder="item.placeholder"
              />
              <el-input v-else v-model="draft[item.key]" :placeholder="item.placeholder" />
              <div v-if="item.help" class="field-help">{{ item.help }}</div>
            </el-form-item>
          </el-form>

          <div class="card-actions">
            <el-button type="primary" :loading="saving" @click="saveGroup(group)">保存这一组</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="advanced-card">
      <template #header>
        <div class="card-head">
          <div>
            <strong>高级配置</strong>
            <p>给开发人员排查用，普通运营不用改这里。</p>
          </div>
          <el-button text type="primary" @click="advancedVisible = !advancedVisible">
            {{ advancedVisible ? '收起' : '展开' }}
          </el-button>
        </div>
      </template>

      <el-table v-show="advancedVisible" v-loading="loading" border :data="configList">
        <el-table-column label="说明" prop="remark" min-width="180" show-overflow-tooltip />
        <el-table-column label="配置值" prop="cfgValue" min-width="260" show-overflow-tooltip />
        <el-table-column label="配置键" prop="cfgKey" min-width="220" />
        <el-table-column label="位置" prop="scope" width="120" />
        <el-table-column label="操作" width="90" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialog.visible" title="编辑高级配置" width="680px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="配置说明" prop="remark">
          <el-input v-model="form.remark" placeholder="例如：首页中文标题" />
        </el-form-item>
        <el-form-item label="配置值" prop="cfgValue">
          <el-input v-model="form.cfgValue" type="textarea" :rows="6" placeholder="请输入要展示的内容" />
        </el-form-item>
        <el-form-item label="配置键" prop="cfgKey">
          <el-input v-model="form.cfgKey" disabled />
        </el-form-item>
        <el-form-item label="作用位置" prop="scope">
          <el-input v-model="form.scope" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="dialog.visible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ContentConfig" lang="ts">
import {
  addContentConfig,
  getContentConfig,
  listContentConfig,
  updateContentConfig
} from '@/api/content/config';
import { ContentConfigForm, ContentConfigVO } from '@/api/content/config/types';

type FieldType = 'input' | 'textarea' | 'select' | 'bool';

interface ConfigItem {
  key: string;
  label: string;
  remark: string;
  scope: string;
  cfgType: string;
  type: FieldType;
  placeholder?: string;
  help?: string;
  options?: Array<{ label: string; value: string }>;
  defaultValue: string;
}

interface ConfigGroup {
  title: string;
  desc: string;
  tag: string;
  items: ConfigItem[];
}

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const saving = ref(false);
const advancedVisible = ref(false);
const configList = ref<ContentConfigVO[]>([]);
const draft = reactive<Record<string, string>>({});
const formRef = ref<ElFormInstance>();

const configGroups: ConfigGroup[] = [
  {
    title: '首页展示',
    desc: '控制公开前台首页第一屏看到的标题和介绍。',
    tag: '前台首页',
    items: [
      {
        key: 'brand.title_zh',
        label: '网站中文名称',
        remark: '前台中文标题',
        scope: 'frontend',
        cfgType: 'string',
        type: 'input',
        defaultValue: '南园 APEC 国际风情数字花园'
      },
      {
        key: 'brand.title_en',
        label: '网站英文名称',
        remark: '前台英文标题',
        scope: 'frontend',
        cfgType: 'string',
        type: 'input',
        defaultValue: 'Nanyuan APEC Digital Garden'
      },
      {
        key: 'hero.title_zh',
        label: '首页主标题',
        remark: '首页中文主标题',
        scope: 'frontend',
        cfgType: 'string',
        type: 'input',
        defaultValue: '在南园，遇见亚太'
      },
      {
        key: 'hero.subtitle_zh',
        label: '首页介绍',
        remark: '首页中文简介',
        scope: 'frontend',
        cfgType: 'string',
        type: 'textarea',
        defaultValue: '从 iN 城市广场出发，串联南园街区与 APEC 21 个经济体的数字文化体验。'
      }
    ]
  },
  {
    title: '中心位置与主题',
    desc: '控制默认中心点、前台视觉风格和主题切换。',
    tag: '显示控制',
    items: [
      {
        key: 'project.center_zh',
        label: '默认中心位置',
        remark: '中心定位中文',
        scope: 'frontend',
        cfgType: 'string',
        type: 'input',
        help: '目前按你的要求默认使用 iN 城市广场。',
        defaultValue: 'iN 城市广场'
      },
      {
        key: 'ui.style',
        label: '视觉风格名称',
        remark: '前台视觉风格',
        scope: 'frontend',
        cfgType: 'string',
        type: 'input',
        defaultValue: 'Liquid Glass'
      },
      {
        key: 'theme.default',
        label: '默认主题',
        remark: '默认主题',
        scope: 'frontend',
        cfgType: 'string',
        type: 'select',
        options: [
          { label: '深色', value: 'dark' },
          { label: '浅色', value: 'light' }
        ],
        defaultValue: 'dark'
      },
      {
        key: 'theme.lock',
        label: '是否禁止游客切换主题',
        remark: '是否锁定主题',
        scope: 'frontend',
        cfgType: 'bool',
        type: 'bool',
        defaultValue: 'false'
      }
    ]
  },
  {
    title: '分享信息',
    desc: '以后微信分享、二维码分享会优先读取这里。',
    tag: '传播分享',
    items: [
      {
        key: 'share.title_zh',
        label: '分享标题',
        remark: '分享中文标题',
        scope: 'frontend',
        cfgType: 'string',
        type: 'input',
        defaultValue: '南园 APEC 国际风情数字花园'
      },
      {
        key: 'share.desc_zh',
        label: '分享描述',
        remark: '分享中文描述',
        scope: 'frontend',
        cfgType: 'string',
        type: 'textarea',
        defaultValue: '从 iN 城市广场出发，在南园遇见亚太。'
      },
      {
        key: 'share.cover_url',
        label: '分享封面图地址',
        remark: '分享封面图',
        scope: 'frontend',
        cfgType: 'string',
        type: 'input',
        placeholder: '后续接入素材库后可直接选择图片',
        defaultValue: ''
      }
    ]
  },
  {
    title: '大屏与提示',
    desc: '控制现场大屏或入口页的滚动提示文字。',
    tag: '大屏',
    items: [
      {
        key: 'bigscreen.ticker',
        label: '大屏滚动文字',
        remark: '大屏滚动横幅',
        scope: 'bigscreen',
        cfgType: 'string',
        type: 'textarea',
        defaultValue: '欢迎来到南园 · 在南园遇见亚太 · APEC in Nanyuan'
      }
    ]
  }
];

const dialog = reactive({
  visible: false
});

const initForm: ContentConfigForm = {
  id: undefined,
  cfgKey: '',
  cfgValue: '',
  cfgType: 'string',
  scope: 'frontend',
  remark: ''
};

const form = reactive<ContentConfigForm>({ ...initForm });

const rules: ElFormRules = {
  cfgValue: [{ required: true, message: '请输入配置内容', trigger: 'blur' }]
};

const flatItems = computed(() => configGroups.flatMap((group) => group.items));
const configMap = computed(() => {
  const map = new Map<string, ContentConfigVO>();
  configList.value.forEach((item) => map.set(item.cfgKey, item));
  return map;
});

const getList = async () => {
  loading.value = true;
  try {
    const res = await listContentConfig({ pageNum: 1, pageSize: 200 });
    configList.value = res.rows || [];
    syncDraft();
  } finally {
    loading.value = false;
  }
};

const syncDraft = () => {
  flatItems.value.forEach((item) => {
    const value = configMap.value.get(item.key)?.cfgValue;
    draft[item.key] = value ?? item.defaultValue;
  });
};

const saveGroup = async (group: ConfigGroup) => {
  saving.value = true;
  try {
    for (const item of group.items) {
      await saveItem(item);
    }
    proxy?.$modal.msgSuccess('保存成功，前台刷新后生效');
    await getList();
  } finally {
    saving.value = false;
  }
};

const saveItem = async (item: ConfigItem) => {
  const existing = configMap.value.get(item.key);
  const data: ContentConfigForm = {
    id: existing?.id,
    cfgKey: item.key,
    cfgValue: draft[item.key] ?? '',
    cfgType: item.cfgType,
    scope: item.scope,
    remark: item.remark
  };
  if (existing?.id) {
    await updateContentConfig(data);
  } else {
    await addContentConfig(data);
  }
};

const resetForm = () => {
  Object.assign(form, initForm);
  formRef.value?.clearValidate();
};

const handleUpdate = async (row: ContentConfigVO) => {
  resetForm();
  const res = await getContentConfig(row.id);
  Object.assign(form, res.data);
  dialog.visible = true;
};

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return;
    await updateContentConfig(form);
    proxy?.$modal.msgSuccess('保存成功');
    dialog.visible = false;
    getList();
  });
};

onMounted(() => {
  getList();
});
</script>

<style scoped>
.site-config-page {
  padding-bottom: 28px;
}

.helper-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.helper-copy h2 {
  margin: 0 0 6px;
  font-size: 22px;
  color: #13233d;
}

.helper-copy p,
.card-head p,
.field-help {
  margin: 0;
  color: #6c7a90;
  line-height: 1.7;
}

.config-card {
  margin-bottom: 12px;
}

.config-card :deep(.el-card__body) {
  min-height: 420px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.card-head strong {
  display: block;
  margin-bottom: 4px;
  color: #13233d;
  font-size: 17px;
}

.field-help {
  margin-top: 6px;
  font-size: 12px;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  padding-top: 4px;
}

.advanced-card {
  margin-bottom: 24px;
}

@media (max-width: 768px) {
  .helper-card :deep(.el-card__body) {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
