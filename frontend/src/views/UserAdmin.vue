<template>
  <div class="user-admin-container">
    <div class="page-header">
      <h2>用户管理</h2>
      <button class="add-btn" @click="showAddModal = true">添加用户</button>
    </div>

    <div class="search-bar">
      <input
        v-model="searchParams.username"
        type="text"
        placeholder="用户名"
        class="search-input"
      />
      <input
        v-model="searchParams.nickname"
        type="text"
        placeholder="昵称"
        class="search-input"
      />
      <select v-model="searchParams.roleType" class="search-select">
        <option :value="undefined">全部角色</option>
        <option :value="0">普通用户</option>
        <option :value="1">管理员</option>
      </select>
      <button class="search-btn" @click="loadUsers">搜索</button>
      <button class="reset-btn" @click="resetSearch">重置</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else class="user-table">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>昵称</th>
            <th>邮箱</th>
            <th>手机号</th>
            <th>角色</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.nickname || '-' }}</td>
            <td>{{ user.email || '-' }}</td>
            <td>{{ user.phone || '-' }}</td>
            <td>
              <span :class="['role-tag', user.roleType === 1 ? 'admin' : 'user']">
                {{ roleTypeText[user.roleType] || '未知' }}
              </span>
            </td>
            <td>
              <button
                class="delete-btn"
                @click="handleDelete(user)"
                :disabled="user.roleType === 1 && adminCount <= 1"
              >
                删除
              </button>
            </td>
          </tr>
          <tr v-if="users.length === 0">
            <td colspan="7" class="empty-text">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="total > 0" class="pagination">
      <button
        class="page-btn"
        :disabled="currentPage === 1"
        @click="changePage(currentPage - 1)"
      >
        上一页
      </button>
      <span class="page-info">
        第 {{ currentPage }} / {{ totalPages }} 页，共 {{ total }} 条
      </span>
      <button
        class="page-btn"
        :disabled="currentPage >= totalPages"
        @click="changePage(currentPage + 1)"
      >
        下一页
      </button>
    </div>

    <div v-if="showAddModal" class="modal-overlay" @click.self="closeAddModal">
      <div class="modal">
        <div class="modal-header">
          <h3>添加用户</h3>
          <button class="close-btn" @click="closeAddModal">&times;</button>
        </div>
        <form @submit.prevent="handleAddUser" class="modal-form">
          <div class="form-group">
            <label>用户名 *</label>
            <input
              v-model="addForm.username"
              type="text"
              placeholder="3-20个字符"
              required
              minlength="3"
              maxlength="20"
            />
          </div>
          <div class="form-group">
            <label>密码 *</label>
            <input
              v-model="addForm.password"
              type="password"
              placeholder="6-20个字符"
              required
              minlength="6"
              maxlength="20"
            />
          </div>
          <div class="form-group">
            <label>昵称</label>
            <input v-model="addForm.nickname" type="text" placeholder="请输入昵称" />
          </div>
          <div class="form-group">
            <label>邮箱</label>
            <input v-model="addForm.email" type="email" placeholder="请输入邮箱" />
          </div>
          <div class="form-group">
            <label>手机号</label>
            <input v-model="addForm.phone" type="tel" placeholder="请输入手机号" />
          </div>
          <div class="form-group">
            <label>角色</label>
            <select v-model="addForm.roleType">
              <option :value="0">普通用户</option>
              <option :value="1">管理员</option>
            </select>
          </div>
          <div class="modal-actions">
            <button type="button" class="cancel-btn" @click="closeAddModal">取消</button>
            <button type="submit" class="submit-btn" :disabled="submitting">
              {{ submitting ? '提交中...' : '提交' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <div v-if="message.show" :class="['message', message.type]">
      {{ message.text }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { userAdminApi } from '@/api/userAdmin'
import type { User, UserQueryParams, UserCreateRequest } from '@/types/user'

const roleTypeText: Record<number, string> = {
  0: '普通用户',
  1: '管理员'
}

const loading = ref(false)
const submitting = ref(false)
const users = ref<User[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const showAddModal = ref(false)
const adminCount = ref(0)

const searchParams = reactive<UserQueryParams>({
  username: '',
  nickname: '',
  roleType: undefined
})

const addForm = reactive<UserCreateRequest>({
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: '',
  roleType: 0
})

const message = reactive({
  show: false,
  type: 'success',
  text: ''
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const showMessage = (text: string, type: 'success' | 'error' = 'success') => {
  message.text = text
  message.type = type
  message.show = true
  setTimeout(() => {
    message.show = false
  }, 3000)
}

const loadUsers = async () => {
  loading.value = true
  try {
    const params: UserQueryParams = {
      ...searchParams,
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const result = await userAdminApi.listUsers(params)
    if (result.success) {
      users.value = result.data.records
      total.value = result.data.total
      adminCount.value = users.value.filter(u => u.roleType === 1).length
    } else {
      showMessage(result.message, 'error')
    }
  } catch (e) {
    showMessage('加载用户列表失败', 'error')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchParams.username = ''
  searchParams.nickname = ''
  searchParams.roleType = undefined
  currentPage.value = 1
  loadUsers()
}

const changePage = (page: number) => {
  currentPage.value = page
  loadUsers()
}

const closeAddModal = () => {
  showAddModal.value = false
  addForm.username = ''
  addForm.password = ''
  addForm.nickname = ''
  addForm.email = ''
  addForm.phone = ''
  addForm.roleType = 0
}

const handleAddUser = async () => {
  if (addForm.username.length < 3 || addForm.username.length > 20) {
    showMessage('用户名长度需在3-20个字符之间', 'error')
    return
  }
  if (addForm.password.length < 6 || addForm.password.length > 20) {
    showMessage('密码长度需在6-20个字符之间', 'error')
    return
  }

  submitting.value = true
  try {
    const result = await userAdminApi.createUser(addForm)
    if (result.success) {
      showMessage('用户创建成功')
      closeAddModal()
      loadUsers()
    } else {
      showMessage(result.message, 'error')
    }
  } catch (e) {
    showMessage('创建用户失败', 'error')
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (user: User) => {
  if (!confirm(`确定要删除用户 "${user.username}" 吗？`)) {
    return
  }

  try {
    const result = await userAdminApi.deleteUser(user.id)
    if (result.success) {
      showMessage('用户删除成功')
      loadUsers()
    } else {
      showMessage(result.message, 'error')
    }
  } catch (e) {
    showMessage('删除用户失败', 'error')
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-admin-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #333;
}

.add-btn {
  padding: 10px 20px;
  background: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.add-btn:hover {
  background: #40a9ff;
}

.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.search-input,
.search-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.search-input {
  width: 150px;
}

.search-select {
  width: 120px;
}

.search-btn,
.reset-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.search-btn {
  background: #1890ff;
  color: white;
}

.search-btn:hover {
  background: #40a9ff;
}

.reset-btn {
  background: #f0f0f0;
  color: #666;
}

.reset-btn:hover {
  background: #e0e0e0;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #666;
}

.user-table {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-table table {
  width: 100%;
  border-collapse: collapse;
}

.user-table th,
.user-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

.user-table th {
  background: #fafafa;
  font-weight: 600;
  color: #333;
}

.user-table tr:hover {
  background: #f5f5f5;
}

.empty-text {
  text-align: center;
  color: #999;
  padding: 40px;
}

.role-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.role-tag.admin {
  background: #fff1f0;
  color: #f5222d;
}

.role-tag.user {
  background: #e6f7ff;
  color: #1890ff;
}

.delete-btn {
  padding: 4px 12px;
  background: #fff1f0;
  color: #f5222d;
  border: 1px solid #ffa39e;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.delete-btn:hover:not(:disabled) {
  background: #f5222d;
  color: white;
}

.delete-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
}

.page-btn {
  padding: 8px 16px;
  background: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
}

.page-btn:hover:not(:disabled) {
  border-color: #1890ff;
  color: #1890ff;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 14px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 8px;
  width: 400px;
  max-width: 90%;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.modal-header h3 {
  margin: 0;
  font-size: 16px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
}

.close-btn:hover {
  color: #333;
}

.modal-form {
  padding: 20px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
  color: #333;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #1890ff;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.cancel-btn,
.submit-btn {
  padding: 8px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.cancel-btn {
  background: #f0f0f0;
  color: #666;
}

.cancel-btn:hover {
  background: #e0e0e0;
}

.submit-btn {
  background: #1890ff;
  color: white;
}

.submit-btn:hover:not(:disabled) {
  background: #40a9ff;
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.message {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 4px;
  font-size: 14px;
  z-index: 1001;
}

.message.success {
  background: #f6ffed;
  border: 1px solid #b7eb8f;
  color: #52c41a;
}

.message.error {
  background: #fff1f0;
  border: 1px solid #ffa39e;
  color: #f5222d;
}
</style>
