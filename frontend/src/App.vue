<template>
  <el-container class="app-container">
    <el-aside width="220px" class="app-aside" v-if="userStore.isLoggedIn">
      <div class="app-logo">
        <h2>物流智能问答</h2>
      </div>
      <el-menu
        :default-active="currentRoute"
        router
        class="app-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>工作台</span>
        </el-menu-item>
        <el-menu-item index="/waybill">
          <el-icon><Document /></el-icon>
          <span>运单管理</span>
        </el-menu-item>
        <el-menu-item index="/cargo">
          <el-icon><Box /></el-icon>
          <span>货物管理</span>
        </el-menu-item>
        <el-menu-item index="/chat">
          <el-icon><ChatDotRound /></el-icon>
          <span>智能问答</span>
        </el-menu-item>
        <el-menu-item index="/knowledge">
          <el-icon><Reading /></el-icon>
          <span>知识库管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="app-header" v-if="userStore.isLoggedIn">
        <div class="header-title">物流行业智能问答系统</div>
        <div class="header-user">
          <el-dropdown>
            <span class="user-name">{{ userStore.userInfo?.username }}</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from './store/user'
import { HomeFilled, Document, Box, ChatDotRound, Reading } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const currentRoute = computed(() => route.path)

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.app-container { height: 100vh; }
.app-aside { background-color: #304156; }
.app-logo { height: 60px; display: flex; align-items: center; justify-content: center; color: #fff; }
.app-logo h2 { font-size: 18px; margin: 0; }
.app-menu { border-right: none; }
.app-header {
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e6e6e6;
}
.header-title { font-size: 16px; font-weight: bold; color: #333; }
.user-name { color: #409EFF; cursor: pointer; }
.app-main { background-color: #f0f2f5; padding: 20px; }
</style>

<style>
body {
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}
</style>
