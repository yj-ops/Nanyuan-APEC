import axios from 'axios';

const client = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
});

client.interceptors.response.use(
  (res) => {
    const data = res.data;
    if (data && typeof data === 'object' && 'code' in data) {
      if (data.code === 200) return data;
      return Promise.reject(new Error(data.msg || `Error ${data.code}`));
    }
    return res.data;
  },
  (err) => {
    console.error('[API ERROR]', err?.message || err);
    return Promise.reject(err);
  }
);

export default client;
