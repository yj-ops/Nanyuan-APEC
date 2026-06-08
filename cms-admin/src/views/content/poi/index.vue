<template>
  <div class="p-2">
    <el-card shadow="hover" class="mb-[10px]">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="街道">
          <el-select v-model="queryParams.streetId" placeholder="请选择街道" style="width: 240px" @change="handleStreetChange">
            <el-option
              v-for="street in streets"
              :key="street.id"
              :label="`${street.streetName}（${street.streetCode}）`"
              :value="street.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.category" clearable placeholder="请选择分类">
            <el-option label="南园" value="nanyuan" />
            <el-option label="APEC" value="apec" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.enabled" clearable placeholder="请选择状态">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布">
          <el-select v-model="queryParams.publishStatus" clearable placeholder="请选择发布状态">
            <el-option label="草稿" value="draft" />
            <el-option label="已发布" value="published" />
            <el-option label="已下架" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="编码、名称、副标题" clearable @keyup.enter="getList" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="getList">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover">
      <template #header>
        <el-row :gutter="10">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()">删除</el-button>
          </el-col>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="poiList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="编码" prop="code" min-width="140" />
        <el-table-column label="名称" min-width="180">
          <template #default="scope">
            {{ getLocaleName(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column label="分类" prop="category" width="110" />
        <el-table-column label="经纬度" min-width="180">
          <template #default="scope">
            {{ scope.row.lat }}, {{ scope.row.lng }}
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="90" />
        <el-table-column label="发布状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="publishStatusType(scope.row.publishStatus)">
              {{ publishStatusLabel(scope.row.publishStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="启用" width="110" align="center">
          <template #default="scope">
            <el-switch
              :model-value="scope.row.enabled === 1"
              @change="(val: boolean) => handleEnabledChange(scope.row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">编辑</el-button>
            <el-button v-if="scope.row.publishStatus !== 'published'" link type="success" icon="Promotion" @click="handlePublishStatus(scope.row, 'published')">发布</el-button>
            <el-button v-if="scope.row.publishStatus === 'published'" link type="warning" icon="Close" @click="handlePublishStatus(scope.row, 'offline')">下架</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      />
    </el-card>

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="900px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所属街道" prop="streetId">
              <el-select v-model="form.streetId" placeholder="请选择街道" style="width: 100%">
                <el-option
                  v-for="street in streets"
                  :key="street.id"
                  :label="`${street.streetName}（${street.streetCode}）`"
                  :value="street.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="编码" prop="code">
              <el-input v-model="form.code" placeholder="如 NY-INPLAZA" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择分类">
                <el-option label="南园" value="nanyuan" />
                <el-option label="APEC" value="apec" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="lat">
              <el-input-number v-model="form.lat" :precision="7" :step="0.0000001" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经度" prop="lng">
              <el-input-number v-model="form.lng" :precision="7" :step="0.0000001" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="启用">
              <el-switch v-model="enabledSwitch" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发布状态">
              <el-select v-model="form.publishStatus" style="width: 100%">
                <el-option label="草稿" value="draft" />
                <el-option label="已发布" value="published" />
                <el-option label="已下架" value="offline" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">展示素材</el-divider>
        <el-alert class="mb-[12px]" type="info" :closable="false" show-icon>
          <template #title>先在「素材与视频」上传图片、视频、模型或全景，再把素材 ID 填到这里；不填也可以先保存点位基础内容。</template>
        </el-alert>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="点位图标">
              <el-input v-model="form.iconEmoji" placeholder="如 📍 / 🌺 / 🏙" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="主题色">
              <el-input v-model="form.themeColor" placeholder="#2BB6A6" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="推荐时段">
              <el-input v-model="form.recommendTime" placeholder="如 18:00-21:00 / 全天" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="封面图ID">
              <el-input v-model="form.coverMediaId" placeholder="素材与视频里的图片 ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="视频ID">
              <el-input v-model="form.coverVideoId" placeholder="素材与视频里的视频 ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="模型ID">
              <el-input v-model="form.glbMediaId" placeholder="GLB 模型素材 ID，可不填" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="全景ID">
              <el-input v-model="form.panoramaId" placeholder="全景记录 ID，可不填" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="点位标签">
              <el-select v-model="form.tagIds" multiple clearable filterable placeholder="请选择标签" style="width: 100%">
                <el-option
                  v-for="tag in tagOptions"
                  :key="tag.id"
                  :label="tag.nameZh || tag.code"
                  :value="tag.id"
                >
                  <span>{{ tag.nameZh || tag.code }}</span>
                  <span class="ml-[8px] text-gray-400">{{ tag.code }}</span>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="模型高度">
              <el-input-number v-model="form.altitude" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="旋转角度">
              <el-input-number v-model="form.rotationY" :precision="2" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="模型缩放">
              <el-input-number v-model="form.scale" :precision="2" :step="0.1" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">多语言内容</el-divider>

        <el-tabs v-model="activeLocale">
          <el-tab-pane v-for="item in form.i18nList" :key="item.locale" :label="item.locale" :name="item.locale">
            <el-form-item label="名称">
              <el-input v-model="item.name" placeholder="点位名称" />
            </el-form-item>
            <el-form-item label="副标题">
              <el-input v-model="item.subtitle" placeholder="副标题" />
            </el-form-item>
            <el-form-item label="关键词">
              <el-input v-model="item.keyword" placeholder="关键词" />
            </el-form-item>
            <el-form-item label="简介">
              <el-input v-model="item.descPlain" type="textarea" :rows="4" placeholder="纯文本简介" />
            </el-form-item>
          </el-tab-pane>
        </el-tabs>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">确定</el-button>
        <el-button @click="dialog.visible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ContentPoi" lang="ts">
import { addPoi, delPoi, getPoi, listPoi, updatePoi, updatePoiEnabled, updatePoiPublishStatus } from '@/api/content/poi';
import { PoiForm, PoiI18nItem, PoiQuery, PoiVO } from '@/api/content/poi/types';
import { listManageableStreet } from '@/api/content/street';
import { CmsStreetVO } from '@/api/content/street/types';
import { listTags } from '@/api/content/tag';
import { TagVO } from '@/api/content/tag/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const total = ref(0);
const ids = ref<Array<string | number>>([]);
const multiple = ref(true);
const poiList = ref<PoiVO[]>([]);
const streets = ref<CmsStreetVO[]>([]);
const tagOptions = ref<TagVO[]>([]);
const formRef = ref<ElFormInstance>();
const activeLocale = ref('zh-CN');

const queryParams = reactive<PoiQuery>({
  pageNum: 1,
  pageSize: 10,
  streetId: undefined,
  category: '',
  enabled: undefined,
  publishStatus: '',
  keyword: ''
});

const dialog = reactive({
  visible: false,
  title: ''
});

const createI18nList = (): PoiI18nItem[] => [
  { locale: 'zh-CN', langCode: 'zh', name: '', subtitle: '', keyword: '', descPlain: '', descRich: '' },
  { locale: 'en-US', langCode: 'en', name: '', subtitle: '', keyword: '', descPlain: '', descRich: '' },
  { locale: 'local', langCode: 'local', name: '', subtitle: '', keyword: '', descPlain: '', descRich: '' }
];

const initForm = (): PoiForm => ({
  id: undefined,
  streetId: queryParams.streetId,
  code: '',
  category: 'nanyuan',
  countryCode: '',
  lat: undefined,
  lng: undefined,
  altitude: 0,
  rotationY: 0,
  scale: 1,
  glbMediaId: undefined,
  coverMediaId: undefined,
  coverVideoId: undefined,
  panoramaId: undefined,
  iconEmoji: '',
  themeColor: '',
  recommendTime: '',
  sortOrder: 0,
  enabled: 1,
  publishStatus: 'draft',
  tagIds: [],
  i18nList: createI18nList()
});

const form = reactive<PoiForm>(initForm());
const enabledSwitch = computed({
  get: () => form.enabled === 1,
  set: (value: boolean) => {
    form.enabled = value ? 1 : 0;
  }
});

const rules: ElFormRules = {
  streetId: [{ required: true, message: '请选择街道', trigger: 'change' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  lat: [{ required: true, message: '请输入纬度', trigger: 'blur' }],
  lng: [{ required: true, message: '请输入经度', trigger: 'blur' }]
};

const getList = async () => {
  loading.value = true;
  try {
    const res = await listPoi(queryParams);
    poiList.value = res.rows || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const getLocaleName = (row: PoiVO) => {
  const preferred = row.i18nList?.find((item) => item.locale === 'zh-CN');
  return preferred?.name || row.i18nList?.[0]?.name || '-';
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.streetId = streets.value[0]?.id;
  queryParams.category = '';
  queryParams.enabled = undefined;
  queryParams.publishStatus = '';
  queryParams.keyword = '';
  handleStreetChange();
};

const resetForm = () => {
  Object.assign(form, initForm());
  activeLocale.value = 'zh-CN';
  formRef.value?.clearValidate();
};

const handleSelectionChange = (selection: PoiVO[]) => {
  ids.value = selection.map((item) => item.id);
  multiple.value = !selection.length;
};

const handleAdd = () => {
  resetForm();
  form.streetId = queryParams.streetId;
  dialog.visible = true;
  dialog.title = '新增点位';
};

const handleUpdate = async (row: PoiVO) => {
  resetForm();
  const res = await getPoi(row.id);
  Object.assign(form, res.data);
  form.tagIds = form.tagIds || [];
  if (!form.i18nList || form.i18nList.length === 0) {
    form.i18nList = createI18nList();
  }
  dialog.visible = true;
  dialog.title = '编辑点位';
};

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return;
    if (form.id) {
      await updatePoi(form);
    } else {
      await addPoi(form);
    }
    proxy?.$modal.msgSuccess('保存成功');
    dialog.visible = false;
    getList();
  });
};

const getTagOptions = async () => {
  const streetCode = streets.value.find((street) => street.id === queryParams.streetId)?.streetCode || 'nanyuan';
  const res = await listTags(streetCode);
  tagOptions.value = res.data || [];
};

const getStreets = async () => {
  const res = await listManageableStreet();
  streets.value = res.data || [];
  if (!queryParams.streetId && streets.value.length) {
    queryParams.streetId = streets.value[0].id;
  }
};

const handleStreetChange = async () => {
  await getTagOptions();
  await getList();
};

const handleDelete = async (row?: PoiVO) => {
  const target = row?.id || ids.value;
  await proxy?.$modal.confirm(`确认删除点位 ${target} 吗？`);
  await delPoi(target);
  proxy?.$modal.msgSuccess('删除成功');
  getList();
};

const handleEnabledChange = async (row: PoiVO, value: boolean) => {
  await updatePoiEnabled(row.id, value ? 1 : 0);
  proxy?.$modal.msgSuccess('状态已更新');
  getList();
};

const publishStatusLabel = (status?: string) => {
  if (status === 'published') return '已发布';
  if (status === 'offline') return '已下架';
  return '草稿';
};

const publishStatusType = (status?: string) => {
  if (status === 'published') return 'success';
  if (status === 'offline') return 'info';
  return 'warning';
};

const handlePublishStatus = async (row: PoiVO, publishStatus: string) => {
  await updatePoiPublishStatus(row.id, publishStatus);
  proxy?.$modal.msgSuccess(publishStatus === 'published' ? '已发布' : '已下架');
  getList();
};

onMounted(async () => {
  await getStreets();
  await getTagOptions();
  await getList();
});
</script>
