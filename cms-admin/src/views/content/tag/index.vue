<template>
  <div class="p-2">
    <el-alert
      class="mb-[10px]"
      type="info"
      show-icon
      :closable="false"
      title="标签用于给点位分类筛选，比如文化、美食、自然、消费、非遗。维护好标签后，在点位管理里直接勾选即可。"
    />

    <el-card shadow="hover" class="mb-[10px]">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="街道">
          <el-select v-model="queryParams.streetId" placeholder="请选择街道" style="width: 240px" @change="getList">
            <el-option
              v-for="street in streets"
              :key="street.id"
              :label="`${street.streetName}（${street.streetCode}）`"
              :value="street.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="标签名称或编码" clearable @keyup.enter="getList" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd">新增标签</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()">删除</el-button>
          </el-col>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="tagList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="中文名称" prop="nameZh" min-width="150" />
        <el-table-column label="英文名称" prop="nameEn" min-width="160" show-overflow-tooltip />
        <el-table-column label="标签编码" prop="code" min-width="140" />
        <el-table-column label="颜色" width="120">
          <template #default="scope">
            <el-tag :color="scope.row.color || undefined" effect="dark">{{ scope.row.color || '默认' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="90" />
        <el-table-column label="操作" width="150" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">编辑</el-button>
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="560px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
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
        <el-form-item label="中文名称" prop="nameZh">
          <el-input v-model="form.nameZh" placeholder="例如：文化" />
        </el-form-item>
        <el-form-item label="英文名称">
          <el-input v-model="form.nameEn" placeholder="例如：Culture" />
        </el-form-item>
        <el-form-item label="标签编码" prop="code">
          <el-input v-model="form.code" placeholder="例如：culture，只用于系统识别" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" :predefine="predefineColors" />
          <span class="ml-[10px] text-gray-400">用于前台标签颜色，可不填。</span>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">确定</el-button>
        <el-button @click="dialog.visible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ContentTag" lang="ts">
import { addContentTag, delContentTag, getContentTag, listContentTags, updateContentTag } from '@/api/content/tag';
import { TagForm, TagQuery, TagVO } from '@/api/content/tag/types';
import { listManageableStreet } from '@/api/content/street';
import { CmsStreetVO } from '@/api/content/street/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const total = ref(0);
const ids = ref<Array<string | number>>([]);
const multiple = ref(true);
const tagList = ref<TagVO[]>([]);
const streets = ref<CmsStreetVO[]>([]);
const formRef = ref<ElFormInstance>();

const queryParams = reactive<TagQuery>({
  pageNum: 1,
  pageSize: 10,
  streetId: undefined,
  keyword: ''
});

const dialog = reactive({
  visible: false,
  title: ''
});

const initForm: TagForm = {
  id: undefined,
  streetId: undefined,
  code: '',
  nameZh: '',
  nameEn: '',
  color: '',
  sortOrder: 0
};

const form = reactive<TagForm>({ ...initForm });

const predefineColors = ['#F7B500', '#FF6B9D', '#3DDC97', '#4DD8C8', '#5B8DEF', '#7C6DFF'];

const rules: ElFormRules = {
  streetId: [{ required: true, message: '请选择街道', trigger: 'change' }],
  nameZh: [{ required: true, message: '请填写中文名称', trigger: 'blur' }],
  code: [{ required: true, message: '请填写标签编码', trigger: 'blur' }]
};

const getList = async () => {
  loading.value = true;
  try {
    const res = await listContentTags({
      ...queryParams,
      keyword: queryParams.keyword || undefined
    });
    tagList.value = res.rows || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.streetId = streets.value[0]?.id;
  queryParams.keyword = '';
  getList();
};

const resetForm = () => {
  Object.assign(form, initForm);
  formRef.value?.clearValidate();
};

const handleSelectionChange = (selection: TagVO[]) => {
  ids.value = selection.map((item) => item.id);
  multiple.value = !selection.length;
};

const handleAdd = () => {
  resetForm();
  form.streetId = queryParams.streetId;
  dialog.visible = true;
  dialog.title = '新增标签';
};

const handleUpdate = async (row: TagVO) => {
  resetForm();
  const res = await getContentTag(row.id);
  Object.assign(form, res.data);
  form.color = normalizeColor(form.color);
  dialog.visible = true;
  dialog.title = '编辑标签';
};

const getStreets = async () => {
  const res = await listManageableStreet();
  streets.value = res.data || [];
  if (!queryParams.streetId && streets.value.length) {
    queryParams.streetId = streets.value[0].id;
  }
};

const normalizeColor = (color?: string) => {
  if (!color) return '';
  const value = color.trim();
  if (/^#[0-9a-fA-F]{6}$/.test(value)) {
    return value.toUpperCase();
  }
  if (/^#[0-9a-fA-F]{3}$/.test(value)) {
    return `#${value[1]}${value[1]}${value[2]}${value[2]}${value[3]}${value[3]}`.toUpperCase();
  }
  const rgb = value.match(/^rgba?\s*\(\s*(\d{1,3})\s*,\s*(\d{1,3})\s*,\s*(\d{1,3})/i);
  if (rgb) {
    const channels = rgb.slice(1, 4).map((item) => Number(item));
    if (channels.every((item) => item >= 0 && item <= 255)) {
      return `#${channels.map((item) => item.toString(16).padStart(2, '0')).join('')}`.toUpperCase();
    }
  }
  return value;
};

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return;
    form.color = normalizeColor(form.color);
    if (form.color && !/^#[0-9A-F]{6}$/.test(form.color)) {
      proxy?.$modal.msgWarning('颜色请选择标准色值，例如 #F7B500');
      return;
    }
    if (form.id) {
      await updateContentTag(form);
    } else {
      await addContentTag(form);
    }
    proxy?.$modal.msgSuccess('保存成功');
    dialog.visible = false;
    getList();
  });
};

const handleDelete = async (row?: TagVO) => {
  const target = row?.id || ids.value;
  await proxy?.$modal.confirm(`确认删除标签 ${target} 吗？`);
  await delContentTag(target);
  proxy?.$modal.msgSuccess('删除成功');
  getList();
};

onMounted(async () => {
  await getStreets();
  await getList();
});
</script>
