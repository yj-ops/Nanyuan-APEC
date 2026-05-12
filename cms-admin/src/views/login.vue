<template>
  <div class="login">
    <div class="login-shell">
      <section class="brand-panel">
        <p class="brand-kicker">NANYUAN APEC CMS</p>
        <h1 class="brand-title">南园APEC后台管理</h1>
        <p class="brand-copy">
          统一维护点位内容、首页配置、分享信息、图片视频和后续全景入口，继续按开发文档推进内容管理后台。
        </p>
      </section>

      <section class="login-panel">
        <div class="login-panel-head">
          <div>
            <p class="panel-kicker">LOGIN</p>
            <h2 class="panel-title">{{ title }}</h2>
          </div>
          <lang-select />
        </div>

        <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" type="text" size="large" auto-complete="off" :placeholder="proxy.$t('login.username')">
              <template #prefix><svg-icon icon-class="user" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              size="large"
              auto-complete="off"
              :placeholder="proxy.$t('login.password')"
              @keyup.enter="handleLogin"
            >
              <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
            </el-input>
          </el-form-item>

          <div class="login-form-foot">
            <el-checkbox v-model="loginForm.rememberMe">{{ proxy.$t('login.rememberPassword') }}</el-checkbox>
            <span class="credential-hint">默认使用当前管理员账号登录</span>
          </div>

          <el-form-item style="width: 100%; margin-bottom: 0">
            <el-button :loading="loading" size="large" type="primary" class="submit-button" @click.prevent="handleLogin">
              <span v-if="!loading">{{ proxy.$t('login.login') }}</span>
              <span v-else>{{ proxy.$t('login.logging') }}</span>
            </el-button>
          </el-form-item>
        </el-form>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useUserStore } from '@/store/modules/user';
import { LoginData } from '@/api/types';
import { to } from 'await-to-js';
import { useI18n } from 'vue-i18n';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const title = import.meta.env.VITE_APP_TITLE;
const userStore = useUserStore();
const router = useRouter();
const { t } = useI18n();

const loginForm = ref<LoginData>({
  tenantId: '000000',
  username: 'admin',
  password: 'admin123',
  rememberMe: false,
  clientId: '',
  grantType: ''
});

const loginRules: ElFormRules = {
  username: [{ required: true, trigger: 'blur', message: t('login.rule.username.required') }],
  password: [{ required: true, trigger: 'blur', message: t('login.rule.password.required') }]
};

const loading = ref(false);
const redirect = ref('/');
const loginRef = ref<ElFormInstance>();

watch(
  () => router.currentRoute.value,
  (newRoute: any) => {
    redirect.value = newRoute.query && newRoute.query.redirect && decodeURIComponent(newRoute.query.redirect);
  },
  { immediate: true }
);

const handleLogin = () => {
  loginRef.value?.validate(async (valid: boolean, fields: any) => {
    if (!valid) {
      console.log('error submit!', fields);
      return;
    }

    loading.value = true;
    if (loginForm.value.rememberMe) {
      localStorage.setItem('username', String(loginForm.value.username));
      localStorage.setItem('password', String(loginForm.value.password));
      localStorage.setItem('rememberMe', String(loginForm.value.rememberMe));
    } else {
      localStorage.removeItem('username');
      localStorage.removeItem('password');
      localStorage.removeItem('rememberMe');
    }

    const [err] = await to(userStore.login(loginForm.value));
    loading.value = false;
    if (!err) {
      await router.push(redirect.value || '/');
    }
  });
};

const getLoginData = () => {
  const username = localStorage.getItem('username');
  const password = localStorage.getItem('password');
  const rememberMe = localStorage.getItem('rememberMe');
  loginForm.value = {
    tenantId: '000000',
    username: username ?? 'admin',
    password: password ?? 'admin123',
    rememberMe: rememberMe === 'true',
    clientId: '',
    grantType: ''
  };
};

onMounted(() => {
  getLoginData();
});
</script>

<style lang="scss" scoped>
.login {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 24px 72px;
  background:
    radial-gradient(circle at 10% 18%, rgba(98, 150, 255, 0.24), transparent 30%),
    radial-gradient(circle at 88% 10%, rgba(70, 211, 198, 0.18), transparent 28%),
    linear-gradient(180deg, #eef4fb 0%, #e4edf8 100%);
}

.login-shell {
  width: min(1060px, 100%);
  display: grid;
  grid-template-columns: minmax(0, 1fr) 400px;
  gap: 24px;
}

.brand-panel,
.login-panel {
  border-radius: 32px;
  background: var(--app-glass-bg);
  border: 1px solid var(--app-glass-border);
  box-shadow:
    var(--app-shadow-lg),
    inset 0 1px 0 var(--app-glass-highlight);
  backdrop-filter: var(--app-glass-blur);
  -webkit-backdrop-filter: var(--app-glass-blur);
}

.brand-panel {
  padding: 40px 36px;
}

.brand-kicker,
.panel-kicker {
  margin: 0 0 10px;
  font-size: 12px;
  letter-spacing: 0.12em;
  color: rgba(25, 43, 74, 0.56);
}

.brand-title {
  margin: 0 0 18px;
  font-size: clamp(34px, 4vw, 52px);
  line-height: 1.06;
  color: #0f1d33;
}

.brand-copy {
  margin: 0;
  font-size: 18px;
  line-height: 1.9;
  color: rgba(25, 43, 74, 0.74);
}

.login-panel {
  padding: 28px 26px 24px;
}

.login-panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
}

.panel-title {
  margin: 0;
  font-size: 28px;
  line-height: 1.15;
  color: #0f1d33;
}

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 18px;
  }

  :deep(.el-input__wrapper) {
    min-height: 52px;
    border-radius: 18px;
    background: rgba(255, 255, 255, 0.72);
    border: 1px solid rgba(255, 255, 255, 0.68);
    box-shadow:
      inset 0 1px 0 rgba(255, 255, 255, 0.88),
      0 8px 16px rgba(66, 109, 162, 0.06);
  }
}

.input-icon {
  height: 39px;
  width: 14px;
  margin-left: 0;
}

.login-form-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 4px 0 22px;
}

.credential-hint {
  font-size: 12px;
  color: rgba(25, 43, 74, 0.54);
  text-align: right;
}

.submit-button {
  width: 100%;
  min-height: 52px;
  border: none;
  border-radius: 18px;
  background: linear-gradient(135deg, #7aa9ff, #46d3c6);
  color: #081423;
  box-shadow: 0 18px 28px rgba(94, 141, 255, 0.22);
}

@media (max-width: 1080px) {
  .login-shell {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .login {
    padding: 18px 14px 60px;
  }

  .brand-panel,
  .login-panel {
    border-radius: 24px;
  }

  .login-form-foot {
    flex-direction: column;
    align-items: flex-start;
  }

  .credential-hint {
    text-align: left;
  }
}
</style>
