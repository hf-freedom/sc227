<template>
  <div id="app">
    <nav class="nav">
      <div class="nav-title">会员储值系统</div>
      <div class="nav-links">
        <router-link to="/">会员列表</router-link>
        <router-link to="/statistics">统计数据</router-link>
      </div>
    </nav>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
#app {
  min-height: 100vh;
  background: #f5f7fa;
}
.nav {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}
.nav-title {
  color: white;
  font-size: 20px;
  font-weight: bold;
}
.nav-links a {
  color: white;
  text-decoration: none;
  margin-left: 20px;
  padding: 8px 16px;
  border-radius: 4px;
  transition: background 0.3s;
}
.nav-links a:hover {
  background: rgba(255,255,255,0.2);
}
.nav-links a.router-link-active {
  background: rgba(255,255,255,0.3);
}
.main {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}
</style>
