<template>
  <div class="p-2 street-page">
    <el-card shadow="never" class="mb-[12px]">
      <el-form :model="queryParams" inline>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="街道名称 / 编码 / 简称" clearable @keyup.enter="getList" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" clearable placeholder="全部" style="width: 140px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="getList">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="table-head">
          <strong>街道管理</strong>
          <div>
            <el-button type="primary" icon="Plus" @click="handleAdd">新增街道</el-button>
            <el-button type="danger" icon="Delete" :disabled="!selectedIds.length" @click="handleDelete()">删除</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" border :data="streetList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="48" align="center" />
        <el-table-column label="街道名称" prop="streetName" min-width="150" />
        <el-table-column label="编码" prop="streetCode" min-width="120" />
        <el-table-column label="简称" prop="shortName" width="100" />
        <el-table-column label="路径前缀" prop="pathPrefix" width="130" />
        <el-table-column label="绑定域名" prop="domain" min-width="160" show-overflow-tooltip />
        <el-table-column label="联系人" prop="contactName" width="110" />
        <el-table-column label="状态" prop="status" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" round>{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="80" align="center" />
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="success" icon="View" @click="handlePreview(row)">预览</el-button>
            <el-button link type="primary" icon="Edit" @click="handleUpdate(row)">编辑</el-button>
            <el-button v-if="row.status === 1" link type="warning" icon="CircleClose" @click="changeStatus(row, 0)">停用</el-button>
            <el-button v-else link type="success" icon="CircleCheck" @click="changeStatus(row, 1)">启用</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="720px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="108px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="街道名称" prop="streetName">
              <el-input v-model="form.streetName" placeholder="例如：南园街道" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="街道编码" prop="streetCode">
              <el-input v-model="form.streetCode" placeholder="例如：nanyuan" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="简称" prop="shortName">
              <el-input v-model="form.shortName" placeholder="例如：南园" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="路径前缀" prop="pathPrefix">
              <el-input v-model="form.pathPrefix" placeholder="例如：/nanyuan" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="绑定域名" prop="domain">
              <el-input v-model="form.domain" placeholder="street.example.com" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Logo 地址" prop="logoUrl">
              <el-input v-model="form.logoUrl" placeholder="https:// 或 /upload/..." />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="form.contactName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio-button :label="1">启用</el-radio-button>
                <el-radio-button :label="0">停用</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number v-model="form.sortOrder" :min="0" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" :rows="3" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="dialog.visible = false">取消</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup name="ContentStreet" lang="ts">
import {
  addStreet,
  delStreet,
  disableStreet,
  enableStreet,
  getStreet,
  listStreet,
  updateStreet
} from '@/api/content/street';
import { CmsStreetForm, CmsStreetQuery, CmsStreetVO } from '@/api/content/street/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const streetList = ref<CmsStreetVO[]>([]);
const selectedIds = ref<Array<number | string>>([]);
const total = ref(0);
const formRef = ref<ElFormInstance>();

const queryParams = reactive<CmsStreetQuery>({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: undefined
});

const initForm: CmsStreetForm = {
  id: undefined,
  streetCode: '',
  streetName: '',
  shortName: '',
  domain: '',
  pathPrefix: '',
  logoUrl: '',
  contactName: '',
  contactPhone: '',
  status: 1,
  sortOrder: 0,
  remark: ''
};

const form = reactive<CmsStreetForm>({ ...initForm });

const rules: ElFormRules = {
  streetName: [{ required: true, message: '请输入街道名称', trigger: 'blur' }],
  streetCode: [{ required: true, message: '请输入街道编码', trigger: 'blur' }]
};

const dialog = reactive({
  visible: false,
  title: ''
});

const getList = async () => {
  loading.value = true;
  try {
    const res = await listStreet(queryParams);
    streetList.value = res.rows || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.keyword = '';
  queryParams.status = undefined;
  getList();
};

const resetForm = () => {
  Object.assign(form, initForm);
  formRef.value?.clearValidate();
};

const handleSelectionChange = (selection: CmsStreetVO[]) => {
  selectedIds.value = selection.map((item) => item.id);
};

const handleAdd = () => {
  resetForm();
  dialog.title = '新增街道';
  dialog.visible = true;
};

const handleUpdate = async (row: CmsStreetVO) => {
  resetForm();
  const res = await getStreet(row.id);
  Object.assign(form, res.data);
  dialog.title = '编辑街道';
  dialog.visible = true;
};

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return;
    if (form.id) {
      await updateStreet(form);
    } else {
      await addStreet(form);
    }
    proxy?.$modal.msgSuccess('保存成功');
    dialog.visible = false;
    await getList();
  });
};

const handleDelete = async (row?: CmsStreetVO) => {
  const ids = row?.id || selectedIds.value;
  if (!ids || (Array.isArray(ids) && ids.length === 0)) return;
  await proxy?.$modal.confirm('确定删除选中的街道吗？');
  await delStreet(ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

const changeStatus = async (row: CmsStreetVO, status: number) => {
  await proxy?.$modal.confirm(`确定${status === 1 ? '启用' : '停用'} ${row.streetName} 吗？`);
  if (status === 1) {
    await enableStreet(row.id);
  } else {
    await disableStreet(row.id);
  }
  proxy?.$modal.msgSuccess('状态已更新');
  await getList();
};

const handlePreview = (row: CmsStreetVO) => {
  const url = new URL(`${import.meta.env.BASE_URL}demo1/index.html`, window.location.origin);
  url.searchParams.set('street', row.streetCode);
  url.searchParams.set('api', import.meta.env.VITE_APP_BASE_API);
  window.open(url.toString(), '_blank', 'noopener,noreferrer');
};

onMounted(getList);
</script>

<style scoped>
.table-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.street-page :deep(.el-card) {
  border-radius: 8px;
}
</style>
