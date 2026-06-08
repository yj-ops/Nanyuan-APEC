<template>
  <div class="p-2 street-user-page">
    <el-card shadow="hover" class="mb-[10px]">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="用户名称">
          <el-input v-model="queryParams.userName" placeholder="请输入用户名" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="queryParams.phonenumber" placeholder="请输入手机号" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="街道">
          <el-select v-model="queryParams.streetId" clearable filterable placeholder="全部街道" style="width: 220px">
            <el-option v-for="street in streets" :key="street.id" :label="street.streetName" :value="street.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="街道身份">
          <el-select v-model="queryParams.roleType" clearable placeholder="全部身份" style="width: 150px">
            <el-option v-for="item in roleTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" clearable placeholder="全部状态" style="width: 120px">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover">
      <template #header>
        <el-row :gutter="10">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="openBindDialog()">绑定街道</el-button>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" :search="false" @query-table="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="userList">
        <el-table-column label="用户名" prop="userName" min-width="130" show-overflow-tooltip />
        <el-table-column label="昵称" prop="nickName" min-width="120" show-overflow-tooltip />
        <el-table-column label="手机号" prop="phonenumber" width="130" />
        <el-table-column label="已绑定街道" min-width="220">
          <template #default="{ row }">
            <el-space wrap>
              <el-tag v-for="street in row.streets" :key="street.relId" type="success" effect="plain">
                {{ street.streetName }}
              </el-tag>
              <span v-if="!row.streets?.length" class="text-muted">未绑定</span>
            </el-space>
          </template>
        </el-table-column>
        <el-table-column label="街道身份" min-width="170">
          <template #default="{ row }">
            <el-space wrap>
              <el-tag v-for="street in row.streets" :key="`${street.relId}-role`" type="info" effect="plain">
                {{ roleTypeLabel(street.roleType) }}
              </el-tag>
              <span v-if="!row.streets?.length" class="text-muted">-</span>
            </el-space>
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'info'">{{ row.status === '0' ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="170" />
        <el-table-column label="操作" fixed="right" width="230" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="View" @click="openDetail(row)">查看授权</el-button>
            <el-button link type="primary" icon="Connection" @click="openBindDialog(row)">绑定街道</el-button>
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

    <el-dialog v-model="detailDialog.visible" title="授权详情" width="760px" append-to-body>
      <template v-if="detailUser">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">{{ detailUser.userName }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ detailUser.nickName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detailUser.phonenumber || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ detailUser.status === '0' ? '正常' : '停用' }}</el-descriptions-item>
        </el-descriptions>

        <el-table class="mt-[12px]" border :data="detailUser.streets">
          <el-table-column label="街道名称" prop="streetName" min-width="160" />
          <el-table-column label="街道编码" prop="streetCode" min-width="130" />
          <el-table-column label="街道身份" width="140">
            <template #default="{ row }">{{ roleTypeLabel(row.roleType) }}</template>
          </el-table-column>
          <el-table-column label="授权时间" prop="createTime" width="170" />
          <el-table-column label="操作" width="110" align="center">
            <template #default="{ row }">
              <el-button link type="danger" icon="Delete" @click="removeUserStreet(detailUser!, row.streetId)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-dialog>

    <el-dialog v-model="bindDialog.visible" title="绑定街道" width="560px" append-to-body>
      <el-form label-width="96px">
        <el-form-item label="后台用户">
          <el-select
            v-model="bindForm.userId"
            filterable
            remote
            reserve-keyword
            :remote-method="loadUserOptions"
            :loading="userOptionLoading"
            placeholder="请选择后台用户"
            class="w-full"
            :disabled="!!bindDialog.fixedUser"
          >
            <el-option
              v-for="user in userOptions"
              :key="user.userId"
              :label="`${user.nickName || user.userName}（${user.userName}）`"
              :value="user.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="绑定街道">
          <el-select v-model="bindForm.streetIds" multiple filterable placeholder="请选择街道" class="w-full">
            <el-option v-for="street in streets" :key="street.id" :label="street.streetName" :value="street.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="街道身份">
          <el-select v-model="bindForm.roleType" class="w-full">
            <el-option v-for="item in roleTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitBind">保存</el-button>
        <el-button @click="bindDialog.visible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="StreetUserManage" lang="ts">
import { listManageableStreet } from '@/api/content/street';
import { CmsStreetVO } from '@/api/content/street/types';
import {
  bindStreetUser,
  getStreetUser,
  listStreetUser,
  listStreetUserOptions,
  removeStreetUserStreet
} from '@/api/street-cms/streetUser';
import { StreetUserBindForm, StreetUserOptionVO, StreetUserQuery, StreetUserVO } from '@/api/street-cms/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const showSearch = ref(true);
const total = ref(0);
const userList = ref<StreetUserVO[]>([]);
const streets = ref<CmsStreetVO[]>([]);
const userOptions = ref<StreetUserOptionVO[]>([]);
const userOptionLoading = ref(false);
const detailUser = ref<StreetUserVO>();

const roleTypeOptions = [
  { label: '街道管理员', value: 'admin' },
  { label: '内容编辑', value: 'editor' },
  { label: '素材管理员', value: 'media' },
  { label: '数据查看员', value: 'viewer' }
];

const queryParams = reactive<StreetUserQuery>({
  pageNum: 1,
  pageSize: 10,
  userName: '',
  phonenumber: '',
  status: undefined,
  streetId: undefined,
  roleType: undefined
});

const detailDialog = reactive({ visible: false });
const bindDialog = reactive({
  visible: false,
  fixedUser: false
});

const bindForm = reactive<StreetUserBindForm>({
  userId: '',
  streetIds: [],
  roleType: 'viewer'
});

const roleTypeLabel = (value?: string) => roleTypeOptions.find((item) => item.value === value)?.label || value || '-';

const getList = async () => {
  loading.value = true;
  try {
    const res = await listStreetUser(queryParams);
    userList.value = res.rows || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const handleQuery = () => {
  queryParams.pageNum = 1;
  getList();
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.userName = '';
  queryParams.phonenumber = '';
  queryParams.status = undefined;
  queryParams.streetId = undefined;
  queryParams.roleType = undefined;
  getList();
};

const loadBaseOptions = async () => {
  const streetRes = await listManageableStreet();
  streets.value = streetRes.data || [];
};

const loadUserOptions = async (keyword?: string) => {
  userOptionLoading.value = true;
  try {
    const res = await listStreetUserOptions(keyword);
    userOptions.value = res.data || [];
  } finally {
    userOptionLoading.value = false;
  }
};

const openDetail = async (row: StreetUserVO) => {
  const res = await getStreetUser(row.userId);
  detailUser.value = res.data;
  detailDialog.visible = true;
};

const openBindDialog = async (row?: StreetUserVO) => {
  bindDialog.fixedUser = !!row;
  bindForm.userId = row?.userId || '';
  bindForm.streetIds = [];
  bindForm.roleType = 'viewer';
  if (row) {
    userOptions.value = [{ userId: row.userId, userName: row.userName, nickName: row.nickName, status: row.status }];
  } else {
    await loadUserOptions();
  }
  bindDialog.visible = true;
};

const submitBind = async () => {
  if (!bindForm.userId || !bindForm.streetIds.length) {
    proxy?.$modal.msgWarning('请选择用户和街道');
    return;
  }
  await bindStreetUser(bindForm);
  proxy?.$modal.msgSuccess('保存成功');
  bindDialog.visible = false;
  await getList();
};

const removeUserStreet = async (user: StreetUserVO, streetId: string | number) => {
  await proxy?.$modal.confirm(`确认移除 ${user.userName} 的该街道授权吗？`);
  await removeStreetUserStreet(user.userId, streetId);
  proxy?.$modal.msgSuccess('移除成功');
  const res = await getStreetUser(user.userId);
  detailUser.value = res.data;
  await getList();
};

onMounted(async () => {
  await loadBaseOptions();
  await getList();
});
</script>

<style scoped>
.text-muted {
  color: var(--el-text-color-placeholder);
}
</style>
