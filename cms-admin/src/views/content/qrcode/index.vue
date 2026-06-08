<template>
  <div class="p-2">
    <el-alert
      class="mb-[10px]"
      type="info"
      show-icon
      :closable="false"
      title="二维码用于给点位、活动页等生成手机扫码入口。通常选择“点位”，填写点位 ID 后生成即可。"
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
        <el-form-item label="二维码类型">
          <el-select v-model="queryParams.bizType" clearable placeholder="请选择类型" style="width: 180px">
            <el-option label="点位" value="poi" />
            <el-option label="活动" value="activity" />
            <el-option label="路线" value="route" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容ID">
          <el-input v-model="queryParams.bizId" placeholder="如点位 ID：1" clearable @keyup.enter="getList" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="getList">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover">
      <template #header>
        <el-button type="primary" plain icon="Plus" @click="openGenerateDialog">生成二维码</el-button>
      </template>

      <el-table v-loading="loading" border :data="qrcodeList">
        <el-table-column label="二维码类型" width="130">
          <template #default="scope">{{ getBizTypeLabel(scope.row.bizType) }}</template>
        </el-table-column>
        <el-table-column label="内容ID" prop="bizId" width="120" />
        <el-table-column label="扫码地址" prop="url" min-width="360" show-overflow-tooltip />
        <el-table-column label="版本" prop="version" width="90" />
        <el-table-column label="生成时间" prop="createTime" width="180" />
        <el-table-column label="操作" width="150" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Download" @click="downloadQrcode(scope.row)">下载PNG</el-button>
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

    <el-dialog v-model="dialog.visible" title="生成二维码" width="560px" append-to-body>
      <el-form label-width="100px">
        <el-form-item label="所属街道">
          <el-select v-model="generateForm.streetId" style="width: 100%">
            <el-option
              v-for="street in streets"
              :key="street.id"
              :label="`${street.streetName}（${street.streetCode}）`"
              :value="street.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="二维码类型">
          <el-select v-model="generateForm.bizType" style="width: 100%">
            <el-option label="点位" value="poi" />
            <el-option label="活动" value="activity" />
            <el-option label="路线" value="route" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容ID">
          <el-input
            v-model="generateForm.bizIdsText"
            type="textarea"
            :rows="3"
            placeholder="单个或多个 ID 都可以，用英文逗号隔开，例如：1,2,3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitGenerate">生成</el-button>
        <el-button @click="dialog.visible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ContentQrcode" lang="ts">
import FileSaver from 'file-saver';
import { downloadQrcodeBlob, generateQrcode, generateQrcodeBatch, listQrcode } from '@/api/content/qrcode';
import { QrcodeQuery, QrcodeVO } from '@/api/content/qrcode/types';
import { listManageableStreet } from '@/api/content/street';
import { CmsStreetVO } from '@/api/content/street/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const total = ref(0);
const qrcodeList = ref<QrcodeVO[]>([]);
const streets = ref<CmsStreetVO[]>([]);

const queryParams = reactive<QrcodeQuery>({
  pageNum: 1,
  pageSize: 10,
  streetId: undefined,
  bizType: '',
  bizId: undefined
});

const dialog = reactive({
  visible: false
});

const generateForm = reactive({
  streetId: undefined as string | number | undefined,
  bizType: 'poi',
  bizIdsText: ''
});

const getBizTypeLabel = (type?: string) => {
  if (type === 'poi') return '点位';
  if (type === 'activity') return '活动';
  if (type === 'route') return '路线';
  return type || '-';
};

const getList = async () => {
  loading.value = true;
  try {
    const res = await listQrcode({
      ...queryParams,
      bizType: queryParams.bizType || undefined,
      bizId: queryParams.bizId || undefined
    });
    qrcodeList.value = res.rows || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.streetId = streets.value[0]?.id;
  queryParams.bizType = '';
  queryParams.bizId = undefined;
  getList();
};

const openGenerateDialog = () => {
  generateForm.streetId = queryParams.streetId;
  generateForm.bizType = 'poi';
  generateForm.bizIdsText = '';
  dialog.visible = true;
};

const submitGenerate = async () => {
  const bizIds = generateForm.bizIdsText
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean);
  if (bizIds.length === 0) {
    proxy?.$modal.msgWarning('请先填写内容ID');
    return;
  }
  if (!generateForm.streetId) {
    proxy?.$modal.msgWarning('请先选择街道');
    return;
  }
  if (bizIds.length === 1) {
    await generateQrcode(generateForm.streetId, generateForm.bizType, bizIds[0]);
  } else {
    await generateQrcodeBatch({ streetId: generateForm.streetId, bizType: generateForm.bizType, bizIds });
  }
  proxy?.$modal.msgSuccess('二维码已生成');
  dialog.visible = false;
  getList();
};

const downloadQrcode = async (row: QrcodeVO) => {
  const blob = await downloadQrcodeBlob(row.id);
  FileSaver.saveAs(new Blob([blob]), `二维码-${getBizTypeLabel(row.bizType)}-${row.bizId}.png`);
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
