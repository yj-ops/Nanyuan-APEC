<template>
  <div class="p-2 street-auth-page">
    <el-card shadow="hover" class="mb-[10px]">
      <el-tabs v-model="activeView" @tab-change="handleViewChange">
        <el-tab-pane label="按人员" name="user" />
        <el-tab-pane label="按街道" name="street" />
      </el-tabs>

      <el-form v-if="activeView === 'user'" :model="userQuery" :inline="true">
        <el-form-item label="用户名称">
          <el-input v-model="userQuery.userName" placeholder="请输入用户名" clearable @keyup.enter="queryUsers" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userQuery.phonenumber" placeholder="请输入手机号" clearable @keyup.enter="queryUsers" />
        </el-form-item>
        <el-form-item label="街道">
          <el-select v-model="userQuery.streetId" clearable filterable placeholder="全部街道" style="width: 220px">
            <el-option v-for="street in streets" :key="street.id" :label="street.streetName" :value="street.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="街道身份">
          <el-select v-model="userQuery.roleType" clearable placeholder="全部身份" style="width: 150px">
            <el-option v-for="item in roleTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="userQuery.status" clearable placeholder="全部状态" style="width: 120px">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="queryUsers">查询</el-button>
          <el-button icon="Refresh" @click="resetUserQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-form v-else :model="authQuery" :inline="true">
        <el-form-item label="用户名称">
          <el-input v-model="authQuery.userName" placeholder="请输入用户名" clearable @keyup.enter="queryAuthUsers" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="authQuery.phonenumber" placeholder="请输入手机号" clearable @keyup.enter="queryAuthUsers" />
        </el-form-item>
        <el-form-item label="街道身份">
          <el-select v-model="authQuery.roleType" clearable placeholder="全部身份" style="width: 150px">
            <el-option v-for="item in roleTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="authQuery.status" clearable placeholder="全部状态" style="width: 120px">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="queryAuthUsers">查询</el-button>
          <el-button icon="Refresh" @click="resetAuthQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="activeView === 'user'" shadow="hover">
      <template #header>
        <el-row :gutter="10" align="middle">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="openBindDialog()">绑定街道</el-button>
          </el-col>
          <el-col :span="12">
            <span class="view-hint">按用户查看已绑定街道和街道身份</span>
          </el-col>
          <right-toolbar v-model:show-search="showSearch" :search="false" @query-table="getUserList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="userLoading" border :data="userList">
        <el-table-column label="用户名" prop="userName" min-width="130" show-overflow-tooltip />
        <el-table-column label="昵称" prop="nickName" min-width="120" show-overflow-tooltip />
        <el-table-column label="手机号" prop="phonenumber" width="130" />
        <el-table-column label="已绑定街道" min-width="240">
          <template #default="{ row }">
            <el-space wrap>
              <el-tag v-for="street in row.streets" :key="street.relId" type="success" effect="plain">
                {{ street.streetName }}
              </el-tag>
              <span v-if="!row.streets?.length" class="text-muted">未绑定</span>
            </el-space>
          </template>
        </el-table-column>
        <el-table-column label="街道身份" min-width="180">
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
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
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
        v-show="userTotal > 0"
        v-model:page="userQuery.pageNum"
        v-model:limit="userQuery.pageSize"
        :total="userTotal"
        @pagination="getUserList"
      />
    </el-card>

    <el-row v-else :gutter="12">
      <el-col :xs="24" :lg="6">
        <el-card shadow="hover">
          <template #header>
            <div class="panel-title">
              <span>街道</span>
              <el-button link type="primary" icon="Refresh" @click="loadStreets">刷新</el-button>
            </div>
          </template>
          <el-input v-model="streetKeyword" placeholder="搜索街道" prefix-icon="Search" clearable class="mb-[10px]" />
          <el-scrollbar height="640px">
            <div
              v-for="street in filteredStreets"
              :key="street.id"
              class="street-item"
              :class="{ active: currentStreetId === street.id }"
              @click="selectStreet(street.id)"
            >
              <div class="street-name">{{ street.streetName }}</div>
              <div class="street-code">{{ street.streetCode }}</div>
            </div>
          </el-scrollbar>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="18">
        <el-card shadow="hover">
          <template #header>
            <el-row :gutter="10" align="middle">
              <el-col :span="1.5">
                <el-button type="primary" plain icon="Plus" :disabled="!currentStreetId" @click="openAuthDialog()">添加用户</el-button>
              </el-col>
              <el-col :span="12">
                <span class="current-street">{{ currentStreetName || '请选择街道' }}</span>
              </el-col>
              <right-toolbar v-model:show-search="showSearch" :search="false" @query-table="getAuthList"></right-toolbar>
            </el-row>
          </template>

          <el-table v-loading="authLoading" border :data="authList">
            <el-table-column label="用户名" prop="userName" min-width="130" />
            <el-table-column label="昵称" prop="nickName" min-width="120" />
            <el-table-column label="手机号" prop="phonenumber" width="130" />
            <el-table-column label="街道身份" width="150">
              <template #default="{ row }">
                <el-tag type="info">{{ roleTypeLabel(currentRoleType(row)) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" prop="createTime" width="170" />
            <el-table-column label="操作" fixed="right" width="190" align="center">
              <template #default="{ row }">
                <el-button link type="primary" icon="Edit" @click="openAuthDialog(row)">修改身份</el-button>
                <el-button link type="danger" icon="Delete" @click="removeAuthUser(row)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <pagination
            v-show="authTotal > 0"
            v-model:page="authQuery.pageNum"
            v-model:limit="authQuery.pageSize"
            :total="authTotal"
            @pagination="getAuthList"
          />
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="detailDialog.visible" title="授权详情" width="760px" append-to-body>
      <template v-if="detailUser">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">{{ detailUser.userName }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ detailUser.nickName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detailUser.phonenumber || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ statusLabel(detailUser.status) }}</el-descriptions-item>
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
            <el-option v-for="user in userOptions" :key="user.userId" :label="formatUserOption(user)" :value="user.userId" />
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

    <el-dialog v-model="authDialog.visible" :title="authDialog.title" width="520px" append-to-body>
      <el-form label-width="96px">
        <el-form-item label="当前街道">
          <el-input :model-value="currentStreetName" disabled />
        </el-form-item>
        <el-form-item label="后台用户">
          <el-select
            v-model="authForm.userId"
            filterable
            remote
            reserve-keyword
            :remote-method="loadUserOptions"
            :loading="userOptionLoading"
            placeholder="请选择后台用户"
            class="w-full"
            :disabled="authDialog.editing"
          >
            <el-option v-for="user in userOptions" :key="user.userId" :label="formatUserOption(user)" :value="user.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="街道身份">
          <el-select v-model="authForm.roleType" class="w-full">
            <el-option v-for="item in roleTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitAuth">保存</el-button>
        <el-button @click="authDialog.visible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="StreetAuthManage" lang="ts">
import { listManageableStreet } from '@/api/content/street';
import { CmsStreetVO } from '@/api/content/street/types';
import { addStreetAuthUser, listStreetAuth, removeStreetAuthUser, updateStreetAuthRoleType } from '@/api/street-cms/streetAuth';
import {
  bindStreetUser,
  getStreetUser,
  listStreetUser,
  listStreetUserOptions,
  removeStreetUserStreet
} from '@/api/street-cms/streetUser';
import {
  StreetAuthForm,
  StreetAuthQuery,
  StreetUserBindForm,
  StreetUserOptionVO,
  StreetUserQuery,
  StreetUserVO
} from '@/api/street-cms/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const activeView = ref('user');
const showSearch = ref(true);
const userLoading = ref(false);
const authLoading = ref(false);
const userTotal = ref(0);
const authTotal = ref(0);
const userList = ref<StreetUserVO[]>([]);
const authList = ref<StreetUserVO[]>([]);
const streets = ref<CmsStreetVO[]>([]);
const currentStreetId = ref<string | number>();
const streetKeyword = ref('');
const userOptions = ref<StreetUserOptionVO[]>([]);
const userOptionLoading = ref(false);
const detailUser = ref<StreetUserVO>();

const roleTypeOptions = [
  { label: '街道管理员', value: 'admin' },
  { label: '内容编辑', value: 'editor' },
  { label: '素材管理员', value: 'media' },
  { label: '数据查看员', value: 'viewer' }
];

const userQuery = reactive<StreetUserQuery>({
  pageNum: 1,
  pageSize: 10,
  userName: '',
  phonenumber: '',
  status: undefined,
  streetId: undefined,
  roleType: undefined
});

const authQuery = reactive<StreetAuthQuery>({
  pageNum: 1,
  pageSize: 10,
  streetId: undefined,
  userName: '',
  phonenumber: '',
  roleType: undefined,
  status: undefined
});

const detailDialog = reactive({ visible: false });
const bindDialog = reactive({
  visible: false,
  fixedUser: false
});
const authDialog = reactive({
  visible: false,
  title: '',
  editing: false
});

const bindForm = reactive<StreetUserBindForm>({
  userId: '',
  streetIds: [],
  roleType: 'viewer'
});

const authForm = reactive<StreetAuthForm>({
  streetId: '',
  userId: '',
  roleType: 'viewer'
});

const filteredStreets = computed(() => {
  const keyword = streetKeyword.value.trim().toLowerCase();
  if (!keyword) return streets.value;
  return streets.value.filter((street) =>
    `${street.streetName}${street.streetCode}${street.shortName || ''}`.toLowerCase().includes(keyword)
  );
});

const currentStreetName = computed(() => streets.value.find((street) => street.id === currentStreetId.value)?.streetName || '');

const roleTypeLabel = (value?: string) => roleTypeOptions.find((item) => item.value === value)?.label || value || '-';
const currentRoleType = (row: StreetUserVO) =>
  row.streets?.find((street) => street.streetId === currentStreetId.value)?.roleType || row.streets?.[0]?.roleType;
const statusLabel = (value?: string) => (value === '1' ? '停用' : '正常');
const statusType = (value?: string) => (value === '1' ? 'info' : 'success');
const formatUserOption = (user: StreetUserOptionVO) => `${user.nickName || user.userName}（${user.userName}）`;

const loadStreets = async () => {
  const res = await listManageableStreet();
  streets.value = res.data || [];
  if (!currentStreetId.value && streets.value.length) {
    currentStreetId.value = streets.value[0].id;
    authQuery.streetId = currentStreetId.value;
  }
};

const getUserList = async () => {
  userLoading.value = true;
  try {
    const res = await listStreetUser(userQuery);
    userList.value = res.rows || [];
    userTotal.value = res.total || 0;
  } finally {
    userLoading.value = false;
  }
};

const getAuthList = async () => {
  if (!currentStreetId.value) {
    authList.value = [];
    authTotal.value = 0;
    return;
  }
  authLoading.value = true;
  try {
    authQuery.streetId = currentStreetId.value;
    const res = await listStreetAuth(authQuery);
    authList.value = res.rows || [];
    authTotal.value = res.total || 0;
  } finally {
    authLoading.value = false;
  }
};

const handleViewChange = async () => {
  if (activeView.value === 'user') {
    await getUserList();
  } else {
    await getAuthList();
  }
};

const queryUsers = () => {
  userQuery.pageNum = 1;
  getUserList();
};

const queryAuthUsers = () => {
  authQuery.pageNum = 1;
  getAuthList();
};

const resetUserQuery = () => {
  userQuery.pageNum = 1;
  userQuery.userName = '';
  userQuery.phonenumber = '';
  userQuery.status = undefined;
  userQuery.streetId = undefined;
  userQuery.roleType = undefined;
  getUserList();
};

const resetAuthQuery = () => {
  authQuery.pageNum = 1;
  authQuery.userName = '';
  authQuery.phonenumber = '';
  authQuery.roleType = undefined;
  authQuery.status = undefined;
  getAuthList();
};

const selectStreet = (streetId: string | number) => {
  currentStreetId.value = streetId;
  authQuery.streetId = streetId;
  authQuery.pageNum = 1;
  getAuthList();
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
  await getUserList();
  if (activeView.value === 'street') {
    await getAuthList();
  }
};

const removeUserStreet = async (user: StreetUserVO, streetId: string | number) => {
  await proxy?.$modal.confirm(`确认移除 ${user.userName} 的该街道授权吗？`);
  await removeStreetUserStreet(user.userId, streetId);
  proxy?.$modal.msgSuccess('移除成功');
  const res = await getStreetUser(user.userId);
  detailUser.value = res.data;
  await getUserList();
  await getAuthList();
};

const openAuthDialog = async (row?: StreetUserVO) => {
  if (!currentStreetId.value) {
    proxy?.$modal.msgWarning('请先选择街道');
    return;
  }
  authDialog.editing = !!row;
  authDialog.title = row ? '修改街道身份' : '添加授权用户';
  authForm.streetId = currentStreetId.value;
  authForm.userId = row?.userId || '';
  authForm.roleType = row ? currentRoleType(row) || 'viewer' : 'viewer';
  if (row) {
    userOptions.value = [{ userId: row.userId, userName: row.userName, nickName: row.nickName, status: row.status }];
  } else {
    await loadUserOptions();
  }
  authDialog.visible = true;
};

const submitAuth = async () => {
  if (!authForm.streetId || !authForm.userId) {
    proxy?.$modal.msgWarning('请选择街道和用户');
    return;
  }
  if (authDialog.editing) {
    await updateStreetAuthRoleType(authForm);
  } else {
    await addStreetAuthUser(authForm);
  }
  proxy?.$modal.msgSuccess('保存成功');
  authDialog.visible = false;
  await getAuthList();
  await getUserList();
};

const removeAuthUser = async (row: StreetUserVO) => {
  if (!currentStreetId.value) return;
  await proxy?.$modal.confirm(`确认移除 ${row.userName} 在 ${currentStreetName.value} 下的授权吗？`);
  await removeStreetAuthUser({
    streetId: currentStreetId.value,
    userId: row.userId,
    roleType: currentRoleType(row)
  });
  proxy?.$modal.msgSuccess('移除成功');
  await getAuthList();
  await getUserList();
};

onMounted(async () => {
  await loadStreets();
  await getUserList();
});
</script>

<style scoped>
.panel-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.view-hint,
.current-street,
.text-muted {
  color: var(--el-text-color-secondary);
}

.street-item {
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
}

.street-item + .street-item {
  margin-top: 6px;
}

.street-item:hover,
.street-item.active {
  background: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
}

.street-name {
  font-weight: 600;
}

.street-code {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>
