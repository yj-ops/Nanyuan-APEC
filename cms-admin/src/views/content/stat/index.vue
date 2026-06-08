<template>
  <div class="p-2">
    <el-alert
      class="mb-[10px]"
      type="info"
      show-icon
      :closable="false"
      title="数据看板读取前台上报的浏览、分享和点位访问事件，用来判断哪些内容更受欢迎。"
    />

    <el-card shadow="hover" class="mb-[10px]">
      <el-form :inline="true">
        <el-form-item label="街道">
          <el-select v-model="query.streetId" placeholder="请选择街道" style="width: 240px" @change="getData">
            <el-option
              v-for="street in streets"
              :key="street.id"
              :label="`${street.streetName}（${street.streetCode}）`"
              :value="street.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="dateRange.from" type="datetime" placeholder="可不填" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="dateRange.to" type="datetime" placeholder="可不填" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="getData">刷新数据</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="12" class="mb-[10px]">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover"><div class="metric"><span>总事件</span><strong>{{ overview.totalEvents || 0 }}</strong></div></el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover"><div class="metric"><span>浏览量</span><strong>{{ overview.pageViews || 0 }}</strong></div></el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover"><div class="metric"><span>分享次数</span><strong>{{ overview.shares || 0 }}</strong></div></el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover"><div class="metric"><span>访客会话</span><strong>{{ overview.uniqueSessions || 0 }}</strong></div></el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover">
      <template #header>
        <strong>热门点位 Top 10</strong>
      </template>
      <el-table v-loading="loading" border :data="poiTop">
        <el-table-column label="点位 ID" prop="bizId" />
        <el-table-column label="访问次数" prop="pv" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup name="ContentStat" lang="ts">
import { getPoiTop, getStatOverview } from '@/api/content/stat';
import { PoiTopItem, StatOverview } from '@/api/content/stat/types';
import { listManageableStreet } from '@/api/content/street';
import { CmsStreetVO } from '@/api/content/street/types';

const loading = ref(false);
const streets = ref<CmsStreetVO[]>([]);
const overview = reactive<StatOverview>({
  totalEvents: 0,
  pageViews: 0,
  shares: 0,
  uniqueSessions: 0
});
const poiTop = ref<PoiTopItem[]>([]);
const query = reactive({
  streetId: undefined as string | number | undefined
});
const dateRange = reactive({
  from: '',
  to: ''
});

const getData = async () => {
  loading.value = true;
  try {
    const params = { streetId: query.streetId, from: dateRange.from, to: dateRange.to };
    const [overviewRes, topRes] = await Promise.all([
      getStatOverview(params),
      getPoiTop(10, params)
    ]);
    Object.assign(overview, overviewRes.data || {});
    poiTop.value = topRes.data || [];
  } finally {
    loading.value = false;
  }
};

const getStreets = async () => {
  const res = await listManageableStreet();
  streets.value = res.data || [];
  if (!query.streetId && streets.value.length) {
    query.streetId = streets.value[0].id;
  }
};

onMounted(async () => {
  await getStreets();
  await getData();
});
</script>

<style scoped>
.metric {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.metric span {
  color: #607089;
  font-size: 14px;
}

.metric strong {
  color: #0f1d33;
  font-size: 28px;
}
</style>
