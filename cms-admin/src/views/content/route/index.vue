<template>
  <div class="p-2">
    <el-alert
      class="mb-[10px]"
      type="info"
      show-icon
      :closable="false"
      title="路线管理用于配置前台推荐游览线路。先建路线，再填写途经点位 ID，前台就能按顺序飞行展示。"
    />

    <el-card shadow="hover" class="mb-[10px]">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="状态">
          <el-select v-model="queryParams.enabled" clearable placeholder="请选择状态" style="width: 160px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="路线编码、名称、介绍" clearable @keyup.enter="getList" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="getList">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover">
      <template #header>
        <el-button type="primary" plain icon="Plus" @click="handleAdd">新增路线</el-button>
      </template>

      <el-table v-loading="loading" border :data="routeList">
        <el-table-column label="路线名称" prop="nameZh" min-width="160" />
        <el-table-column label="编码" prop="code" width="140" />
        <el-table-column label="时长" prop="durationMin" width="90">
          <template #default="scope">{{ scope.row.durationMin || 0 }} 分钟</template>
        </el-table-column>
        <el-table-column label="途经点" min-width="220">
          <template #default="scope">
            <el-tag v-for="stop in scope.row.stops || []" :key="stop.stopOrder" class="mr-[6px] mb-[4px]">
              {{ stop.stopOrder }}. {{ stop.poiName || stop.poiId }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="90" />
        <el-table-column label="启用" width="90" align="center">
          <template #default="scope">
            <el-switch
              :model-value="scope.row.enabled"
              :active-value="1"
              :inactive-value="0"
              @change="(value) => handleEnabled(scope.row, value as number)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" align="center">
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

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="860px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="108px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="路线编码" prop="code">
              <el-input v-model="form.code" placeholder="如 nanyuan-half-day" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="中文名称" prop="nameZh">
              <el-input v-model="form.nameZh" placeholder="如 南园半日漫游" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="英文名称">
              <el-input v-model="form.nameEn" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="预计时长">
              <el-input-number v-model="form.durationMin" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="排序">
              <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="中文介绍">
              <el-input v-model="form.descZh" type="textarea" :rows="3" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">途经点位</el-divider>
        <el-alert class="mb-[10px]" type="warning" :closable="false" title="点位 ID 可在「点位管理」表格第一列查看；排序越小越先展示。" />
        <el-table border :data="form.stops">
          <el-table-column label="顺序" width="100">
            <template #default="scope">
              <el-input-number v-model="scope.row.stopOrder" :min="1" controls-position="right" />
            </template>
          </el-table-column>
          <el-table-column label="点位 ID" width="160">
            <template #default="scope">
              <el-input v-model="scope.row.poiId" placeholder="必填" />
            </template>
          </el-table-column>
          <el-table-column label="停留秒数" width="140">
            <template #default="scope">
              <el-input-number v-model="scope.row.staySeconds" :min="1" controls-position="right" />
            </template>
          </el-table-column>
          <el-table-column label="飞行毫秒" width="150">
            <template #default="scope">
              <el-input-number v-model="scope.row.flightDurationMs" :min="500" controls-position="right" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90" align="center">
            <template #default="scope">
              <el-button link type="danger" icon="Delete" @click="removeStop(scope.$index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button class="mt-[10px]" icon="Plus" @click="addStop">添加途经点</el-button>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="dialog.visible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ContentRoute" lang="ts">
import { addRoute, delRoute, getRoute, listRoute, updateRoute, updateRouteEnabled } from '@/api/content/route';
import { RouteForm, RouteQuery, RouteVO } from '@/api/content/route/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const total = ref(0);
const routeList = ref<RouteVO[]>([]);
const formRef = ref<ElFormInstance>();

const queryParams = reactive<RouteQuery>({
  pageNum: 1,
  pageSize: 10,
  enabled: undefined,
  keyword: ''
});

const dialog = reactive({
  visible: false,
  title: ''
});

const initForm: RouteForm = {
  id: undefined,
  code: '',
  nameZh: '',
  nameEn: '',
  durationMin: 0,
  descZh: '',
  descEn: '',
  enabled: 1,
  sortOrder: 0,
  stops: []
};

const form = reactive<RouteForm>({ ...initForm });

const rules: ElFormRules = {
  code: [{ required: true, message: '请输入路线编码', trigger: 'blur' }],
  nameZh: [{ required: true, message: '请输入路线名称', trigger: 'blur' }]
};

const getList = async () => {
  loading.value = true;
  try {
    const res = await listRoute(queryParams);
    routeList.value = res.rows || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const reset = () => {
  Object.assign(form, { ...initForm, stops: [] });
  formRef.value?.resetFields();
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.enabled = undefined;
  queryParams.keyword = '';
  getList();
};

const handleAdd = () => {
  reset();
  dialog.title = '新增路线';
  dialog.visible = true;
};

const handleUpdate = async (row: RouteVO) => {
  reset();
  const res = await getRoute(row.id);
  Object.assign(form, res.data);
  form.stops = [...(res.data.stops || [])];
  dialog.title = '编辑路线';
  dialog.visible = true;
};

const addStop = () => {
  form.stops?.push({
    poiId: '',
    stopOrder: (form.stops?.length || 0) + 1,
    staySeconds: 10,
    flightDurationMs: 4500,
    flightMaxLift: 25,
    flightSkipable: 1
  });
};

const removeStop = (index: number) => {
  form.stops?.splice(index, 1);
};

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return;
    const data = { ...form, stops: (form.stops || []).filter((item) => item.poiId) };
    if (form.id) {
      await updateRoute(form.id, data);
      proxy?.$modal.msgSuccess('修改成功');
    } else {
      await addRoute(data);
      proxy?.$modal.msgSuccess('新增成功');
    }
    dialog.visible = false;
    await getList();
  });
};

const handleEnabled = async (row: RouteVO, enabled: number) => {
  await updateRouteEnabled(row.id, enabled);
  row.enabled = enabled;
  proxy?.$modal.msgSuccess(enabled ? '已启用' : '已停用');
};

const handleDelete = async (row: RouteVO) => {
  await proxy?.$modal.confirm(`确认删除路线 ${row.nameZh} 吗？`);
  await delRoute(row.id);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(getList);
</script>
