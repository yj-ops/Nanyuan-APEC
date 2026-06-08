<template>
  <div class="p-2">
    <el-alert
      class="mb-[10px]"
      type="info"
      show-icon
      :closable="false"
      title="活动横幅用于控制首页 Banner、卡片和弹窗。上线时间内且状态为上线，才会出现在公开前台。"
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
        <el-form-item label="展示位置">
          <el-select v-model="queryParams.type" clearable placeholder="请选择" style="width: 160px">
            <el-option label="首页横幅" value="banner" />
            <el-option label="活动卡片" value="card" />
            <el-option label="弹窗" value="popup" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" clearable placeholder="请选择" style="width: 160px">
            <el-option label="草稿" value="draft" />
            <el-option label="上线" value="online" />
            <el-option label="下线" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="标题或链接" clearable @keyup.enter="getList" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="getList">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover">
      <template #header>
        <el-button type="primary" plain icon="Plus" @click="handleAdd">新增活动</el-button>
      </template>

      <el-table v-loading="loading" border :data="activityList">
        <el-table-column label="标题" prop="titleZh" min-width="180" />
        <el-table-column label="类型" prop="type" width="100" />
        <el-table-column label="关联点位" min-width="130">
          <template #default="scope">{{ scope.row.poiName || scope.row.poiId || '-' }}</template>
        </el-table-column>
        <el-table-column label="展示时间" min-width="260">
          <template #default="scope">{{ scope.row.startTime }} ~ {{ scope.row.endTime }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120" align="center">
          <template #default="scope">
            <el-select :model-value="scope.row.status" @change="(value) => handleStatus(scope.row, value as string)">
              <el-option label="草稿" value="draft" />
              <el-option label="上线" value="online" />
              <el-option label="下线" value="offline" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="90" />
        <el-table-column label="操作" width="170" align="center">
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="760px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="108px">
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
            <el-form-item label="中文标题" prop="titleZh">
              <el-input v-model="form.titleZh" placeholder="如 北美运动体验周" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="英文标题">
              <el-input v-model="form.titleEn" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="展示位置" prop="type">
              <el-select v-model="form.type" style="width: 100%">
                <el-option label="首页横幅" value="banner" />
                <el-option label="活动卡片" value="card" />
                <el-option label="弹窗" value="popup" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="草稿" value="draft" />
                <el-option label="上线" value="online" />
                <el-option label="下线" value="offline" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="请选择开始时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="请选择结束时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="封面素材 ID">
              <el-input v-model="form.coverMediaId" placeholder="素材与视频里的图片 ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联点位 ID">
              <el-input v-model="form.poiId" placeholder="可不填" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="跳转链接">
              <el-input v-model="form.linkUrl" placeholder="可填前台页面、活动链接或点位详情链接" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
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

<script setup name="ContentActivity" lang="ts">
import { addActivity, delActivity, getActivity, listActivity, updateActivity, updateActivityStatus } from '@/api/content/activity';
import { ActivityForm, ActivityQuery, ActivityVO } from '@/api/content/activity/types';
import { listManageableStreet } from '@/api/content/street';
import { CmsStreetVO } from '@/api/content/street/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const total = ref(0);
const activityList = ref<ActivityVO[]>([]);
const streets = ref<CmsStreetVO[]>([]);
const formRef = ref<ElFormInstance>();

const queryParams = reactive<ActivityQuery>({
  pageNum: 1,
  pageSize: 10,
  streetId: undefined,
  type: '',
  status: '',
  keyword: ''
});

const dialog = reactive({ visible: false, title: '' });

const initForm: ActivityForm = {
  id: undefined,
  streetId: undefined,
  titleZh: '',
  titleEn: '',
  type: 'banner',
  coverMediaId: undefined,
  linkUrl: '',
  poiId: undefined,
  startTime: '',
  endTime: '',
  status: 'draft',
  sortOrder: 0
};

const form = reactive<ActivityForm>({ ...initForm });

const rules: ElFormRules = {
  streetId: [{ required: true, message: '请选择街道', trigger: 'change' }],
  titleZh: [{ required: true, message: '请输入中文标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择展示位置', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
};

const getList = async () => {
  loading.value = true;
  try {
    const res = await listActivity(queryParams);
    activityList.value = res.rows || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const reset = () => {
  Object.assign(form, initForm);
  formRef.value?.resetFields();
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.streetId = streets.value[0]?.id;
  queryParams.type = '';
  queryParams.status = '';
  queryParams.keyword = '';
  getList();
};

const handleAdd = () => {
  reset();
  form.streetId = queryParams.streetId;
  dialog.title = '新增活动横幅';
  dialog.visible = true;
};

const handleUpdate = async (row: ActivityVO) => {
  reset();
  const res = await getActivity(row.id);
  Object.assign(form, res.data);
  dialog.title = '编辑活动横幅';
  dialog.visible = true;
};

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return;
    if (form.id) {
      await updateActivity(form);
      proxy?.$modal.msgSuccess('修改成功');
    } else {
      await addActivity(form);
      proxy?.$modal.msgSuccess('新增成功');
    }
    dialog.visible = false;
    await getList();
  });
};

const handleStatus = async (row: ActivityVO, status: string) => {
  await updateActivityStatus(row.id, status);
  row.status = status;
  proxy?.$modal.msgSuccess('状态已更新');
};

const handleDelete = async (row: ActivityVO) => {
  await proxy?.$modal.confirm(`确认删除活动 ${row.titleZh} 吗？`);
  await delActivity(row.id);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

const getStreets = async () => {
  const res = await listManageableStreet();
  streets.value = res.data || [];
  if (!queryParams.streetId && streets.value.length) {
    queryParams.streetId = streets.value[0].id;
  }
};

onMounted(async () => {
  await getStreets();
  await getList();
});
</script>
