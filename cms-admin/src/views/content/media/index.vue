<template>
  <div class="p-2">
    <el-alert
      class="mb-[10px]"
      type="info"
      show-icon
      :closable="false"
      title="素材与视频用于管理前台会展示的图片、视频、模型和全景。可以直接上传文件，也可以先粘贴已有的图片/视频访问地址。"
    />

    <el-card shadow="hover" class="mb-[10px]">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="类型">
          <el-select v-model="queryParams.type" clearable placeholder="请选择类型" style="width: 180px">
            <el-option label="图片" value="image" />
            <el-option label="视频" value="video" />
            <el-option label="GLB模型" value="glb" />
            <el-option label="全景" value="panorama" />
            <el-option label="音频" value="audio" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" clearable placeholder="请选择状态" style="width: 180px">
            <el-option label="可用" value="ready" />
            <el-option label="上传中" value="uploading" />
            <el-option label="转码中" value="transcoding" />
            <el-option label="失败" value="failed" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="标题、OSS Key、VOD ID" clearable @keyup.enter="getList" />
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

      <el-table v-loading="loading" border :data="mediaList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="标题" prop="title" min-width="180" show-overflow-tooltip />
        <el-table-column label="类型" prop="type" width="100" />
        <el-table-column label="状态" prop="status" width="110" />
        <el-table-column label="OSS Key" prop="ossKey" min-width="240" show-overflow-tooltip />
        <el-table-column label="VOD ID" prop="vodId" min-width="130" show-overflow-tooltip />
        <el-table-column label="大小" width="110">
          <template #default="scope">{{ formatSize(scope.row.sizeBytes) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">编辑</el-button>
            <el-button link type="success" icon="Link" @click="handlePlayUrl(scope.row)">播放地址</el-button>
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="104px">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-form-item label="上传文件">
              <el-upload
                drag
                :action="uploadUrl"
                :headers="uploadHeaders"
                :accept="uploadAccept"
                :show-file-list="false"
                :on-success="handleUploadSuccess"
                :on-error="handleUploadError"
              >
                <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                <div class="el-upload__text">把图片或视频拖到这里，或 <em>点击上传</em></div>
                <template #tip>
                  <div class="el-upload__tip">上传成功后会自动填好素材名称和访问地址；如果暂时没有文件，也可以手动粘贴地址。</div>
                </template>
              </el-upload>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="素材类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
                <el-option label="图片" value="image" />
                <el-option label="视频" value="video" />
                <el-option label="GLB模型" value="glb" />
                <el-option label="全景" value="panorama" />
                <el-option label="音频" value="audio" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否可用" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="可用" value="ready" />
                <el-option label="上传中" value="uploading" />
                <el-option label="转码中" value="transcoding" />
                <el-option label="失败" value="failed" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="素材名称">
              <el-input v-model="form.title" placeholder="例如：iN城市广场封面、欢迎视频、首页背景图" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="访问地址" prop="sourceUrl">
              <el-input v-model="form.sourceUrl" placeholder="上传后自动生成；也可以粘贴图片/视频/模型的完整访问地址" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="文件标识">
              <el-input v-model="form.ossKey" placeholder="上传后自动生成；开发排查时才需要看" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="视频地址">
              <el-input v-model="form.hlsUrl" placeholder="视频转码后的 HLS 地址，没有就不用填" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="VOD ID">
              <el-input v-model="form.vodId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="MIME">
              <el-input v-model="form.mime" placeholder="image/webp, video/mp4" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="宽度">
              <el-input-number v-model="form.width" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="高度">
              <el-input-number v-model="form.height" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="时长ms">
              <el-input-number v-model="form.durationMs" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="大小bytes">
              <el-input-number v-model="form.sizeBytes" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="封面图地址">
              <el-input v-model="form.coverUrl" placeholder="视频封面或图片预览地址" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="版权来源">
              <el-input v-model="form.copyright" placeholder="版权、来源、授权说明" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">确定</el-button>
        <el-button @click="dialog.visible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ContentMedia" lang="ts">
import { addMedia, delMedia, getMedia, getMediaPlayUrl, listMedia, updateMedia } from '@/api/content/media';
import { MediaForm, MediaQuery, MediaVO } from '@/api/content/media/types';
import { globalHeaders } from '@/utils/request';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const loading = ref(false);
const total = ref(0);
const ids = ref<Array<string | number>>([]);
const multiple = ref(true);
const mediaList = ref<MediaVO[]>([]);
const formRef = ref<ElFormInstance>();

const queryParams = reactive<MediaQuery>({
  pageNum: 1,
  pageSize: 10,
  type: '',
  status: '',
  keyword: ''
});

const dialog = reactive({
  visible: false,
  title: ''
});

const initForm: MediaForm = {
  id: undefined,
  type: 'image',
  title: '',
  ossKey: '',
  vodId: '',
  hlsUrl: '',
  coverUrl: '',
  width: undefined,
  height: undefined,
  durationMs: undefined,
  sizeBytes: undefined,
  mime: '',
  status: 'ready',
  copyright: '',
  sourceUrl: ''
};

const form = reactive<MediaForm>({ ...initForm });
const uploadUrl = import.meta.env.VITE_APP_BASE_API + '/resource/oss/upload';
const uploadHeaders = computed(() => globalHeaders());
const uploadAccept = computed(() => {
  if (form.type === 'image') return 'image/*';
  if (form.type === 'video') return 'video/*';
  if (form.type === 'audio') return 'audio/*';
  if (form.type === 'glb') return '.glb,.gltf';
  if (form.type === 'panorama') return 'image/*,video/*';
  return '';
});

const rules: ElFormRules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  sourceUrl: [{ required: true, message: '请上传文件或粘贴访问地址', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
};

const getList = async () => {
  loading.value = true;
  try {
    const res = await listMedia(queryParams);
    mediaList.value = res.rows || [];
    total.value = res.total || 0;
  } finally {
    loading.value = false;
  }
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.type = '';
  queryParams.status = '';
  queryParams.keyword = '';
  getList();
};

const resetForm = () => {
  Object.assign(form, initForm);
  formRef.value?.clearValidate();
};

const handleSelectionChange = (selection: MediaVO[]) => {
  ids.value = selection.map((item) => item.id);
  multiple.value = !selection.length;
};

const handleAdd = () => {
  resetForm();
  dialog.visible = true;
  dialog.title = '新增素材';
};

const handleUpdate = async (row: MediaVO) => {
  resetForm();
  const res = await getMedia(row.id);
  Object.assign(form, res.data);
  dialog.visible = true;
  dialog.title = '编辑素材';
};

const submitForm = () => {
  formRef.value?.validate(async (valid) => {
    if (!valid) return;
    if (!form.ossKey && form.sourceUrl) {
      form.ossKey = form.sourceUrl;
    }
    if (form.id) {
      await updateMedia(form);
    } else {
      await addMedia(form);
    }
    proxy?.$modal.msgSuccess('保存成功');
    dialog.visible = false;
    getList();
  });
};

const handleDelete = async (row?: MediaVO) => {
  const target = row?.id || ids.value;
  await proxy?.$modal.confirm(`确认删除素材 ${target} 吗？`);
  await delMedia(target);
  proxy?.$modal.msgSuccess('删除成功');
  getList();
};

const handlePlayUrl = async (row: MediaVO) => {
  const res = await getMediaPlayUrl(row.id);
  await proxy?.$modal.alert(res.data?.url || '暂无可用地址', '播放地址');
};

const handleUploadSuccess = (res: any, file: any) => {
  if (res.code !== 200) {
    proxy?.$modal.msgError(res.msg || '上传失败');
    return;
  }
  const data = res.data || {};
  const fileName = data.originalName || data.fileName || file.name;
  const url = data.url || '';
  form.title = form.title || fileName;
  form.ossKey = data.fileName || data.ossId?.toString() || form.ossKey || url;
  form.sourceUrl = url || form.sourceUrl;
  form.mime = file.raw?.type || form.mime;
  form.sizeBytes = file.size || form.sizeBytes;
  form.status = 'ready';
  if (form.type === 'image' && url) {
    form.coverUrl = url;
  }
  proxy?.$modal.msgSuccess('上传成功，已自动填入素材信息');
};

const handleUploadError = () => {
  proxy?.$modal.msgError('上传失败，请检查文件或稍后重试');
};

const formatSize = (size?: number) => {
  if (!size) return '-';
  if (size < 1024) return `${size} B`;
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`;
  return `${(size / 1024 / 1024).toFixed(1)} MB`;
};

onMounted(() => {
  getList();
});
</script>
