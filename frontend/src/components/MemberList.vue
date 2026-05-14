<template>
  <div class="member-list">
    <div class="card">
      <h2>会员列表</h2>
      
      <div class="create-form">
        <input v-model="newMember.name" placeholder="姓名" class="input">
        <input v-model="newMember.phone" placeholder="手机号" class="input">
        <button @click="createMember" class="btn btn-primary">开户</button>
      </div>

      <div v-if="showRechargeForm" class="recharge-form">
        <h4>快速充值 - {{ currentMember?.name }}</h4>
        <input v-model="rechargeForm.amount" type="number" placeholder="充值金额" class="input">
        <button @click="handleRecharge" class="btn btn-success">确认充值</button>
        <button @click="closeRechargeForm" class="btn btn-secondary">取消</button>
      </div>

      <div v-if="showConsumeForm" class="consume-form">
        <h4>消费扣款 - {{ currentMember?.name }}</h4>
        <div class="deduction-rule">
          <small>扣款顺序：赠送余额优先 → 本金余额后补</small>
        </div>
        <input v-model="consumeForm.amount" type="number" placeholder="消费金额" class="input">
        <input v-model="consumeForm.orderNo" placeholder="订单号" class="input">
        <div v-if="consumeForm.amount && currentMember" class="deduction-preview">
          <div class="preview-row">
            <span>赠送扣：¥{{ getConsumeGiftDeduct() }}</span>
            <span>本金扣：¥{{ getConsumePrincipalDeduct() }}</span>
          </div>
        </div>
        <button @click="handleConsume" class="btn btn-warning">确认消费</button>
        <button @click="closeConsumeForm" class="btn btn-secondary">取消</button>
      </div>

      <div v-if="showRefundForm" class="refund-form">
        <h4>退款处理 - {{ currentMember?.name }}</h4>
        <div class="refund-note">
          <small>⚠️ 赠送金额不可提现，仅退本金部分</small>
        </div>
        <div class="refund-limit">
          <span>可退：</span>
          <span class="limit-amount">¥{{ currentMember?.principalBalance || 0 }}</span>
        </div>
        <input v-model="refundForm.amount" type="number" placeholder="退款金额" class="input">
        <input v-model="refundForm.orderNo" placeholder="原订单号" class="input">
        <div v-if="refundForm.amount && currentMember" class="refund-check" :class="{ error: isRefundInvalid() }">
          <small>{{ isRefundInvalid() ? '❌ 超出可退范围' : '✅ 可正常退款' }}</small>
        </div>
        <button @click="handleRefund" class="btn btn-danger" :disabled="isRefundInvalid()">确认退款</button>
        <button @click="closeRefundForm" class="btn btn-secondary">取消</button>
      </div>

      <div class="table-container">
        <table class="table">
          <thead>
            <tr>
              <th>会员ID</th>
              <th>姓名</th>
              <th>手机号</th>
              <th>等级</th>
              <th>本金余额</th>
              <th>赠送余额</th>
              <th>冻结余额</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="member in members" :key="member.id">
              <td>{{ member.id.substring(0, 8) }}...</td>
              <td>{{ member.name }}</td>
              <td>{{ member.phone }}</td>
              <td><span class="level-badge">{{ getLevelName(member.level) }}</span></td>
              <td class="amount principal">¥{{ member.principalBalance }}</td>
              <td class="amount gift">¥{{ member.giftBalance }}</td>
              <td class="amount frozen">¥{{ member.frozenBalance }}</td>
              <td>
                <button @click="openRechargeForm(member)" class="btn btn-small btn-success">充值</button>
                <button @click="openConsumeForm(member)" class="btn btn-small btn-warning">消费</button>
                <button @click="openRefundForm(member)" class="btn btn-small btn-danger">退款</button>
                <button @click="goToDetail(member.id)" class="btn btn-small">详情</button>
              </td>
            </tr>
            <tr v-if="members.length === 0">
              <td colspan="8" class="empty">暂无会员数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'MemberList',
  data() {
    return {
      members: [],
      newMember: {
        name: '',
        phone: ''
      },
      showRechargeForm: false,
      showConsumeForm: false,
      showRefundForm: false,
      currentMember: null,
      rechargeForm: {
        amount: ''
      },
      consumeForm: {
        amount: '',
        orderNo: ''
      },
      refundForm: {
        amount: '',
        orderNo: ''
      }
    }
  },
  mounted() {
    this.loadMembers()
  },
  methods: {
    async loadMembers() {
      const res = await api.getAllMembers()
      this.members = res.data.data
    },
    async createMember() {
      if (!this.newMember.name || !this.newMember.phone) {
        alert('请填写完整信息')
        return
      }
      await api.createMember(this.newMember)
      this.newMember = { name: '', phone: '' }
      this.loadMembers()
    },
    goToDetail(id) {
      this.$router.push(`/member/${id}`)
    },
    getLevelName(level) {
      const levels = { 1: '普通', 2: '银卡', 3: '金卡', 4: '钻石' }
      return levels[level] || '未知'
    },
    openRechargeForm(member) {
      this.currentMember = member
      this.rechargeForm.amount = ''
      this.showRechargeForm = true
    },
    closeRechargeForm() {
      this.showRechargeForm = false
      this.currentMember = null
    },
    async handleRecharge() {
      if (!this.rechargeForm.amount) {
        alert('请输入充值金额')
        return
      }
      try {
        await api.recharge({
          memberId: this.currentMember.id,
          amount: parseFloat(this.rechargeForm.amount)
        })
        alert('充值成功！')
        this.closeRechargeForm()
        this.loadMembers()
      } catch (e) {
        alert('充值失败：' + e.message)
      }
    },
    openConsumeForm(member) {
      this.currentMember = member
      this.consumeForm = { amount: '', orderNo: '' }
      this.showRechargeForm = false
      this.showConsumeForm = true
    },
    closeConsumeForm() {
      this.showConsumeForm = false
      this.currentMember = null
    },
    async handleConsume() {
      if (!this.consumeForm.amount || !this.consumeForm.orderNo) {
        alert('请填写完整信息')
        return
      }
      try {
        await api.consume({
          memberId: this.currentMember.id,
          amount: parseFloat(this.consumeForm.amount),
          orderNo: this.consumeForm.orderNo
        })
        alert('消费成功！')
        this.closeConsumeForm()
        this.loadMembers()
      } catch (e) {
        alert('消费失败：' + e.message)
      }
    },
    getConsumeGiftDeduct() {
      if (!this.consumeForm.amount || !this.currentMember) return 0
      const amount = parseFloat(this.consumeForm.amount)
      const giftBalance = parseFloat(this.currentMember.giftBalance)
      return Math.min(amount, giftBalance).toFixed(2)
    },
    getConsumePrincipalDeduct() {
      if (!this.consumeForm.amount || !this.currentMember) return 0
      const amount = parseFloat(this.consumeForm.amount)
      const giftBalance = parseFloat(this.currentMember.giftBalance)
      return Math.max(0, amount - giftBalance).toFixed(2)
    },
    openRefundForm(member) {
      this.currentMember = member
      this.refundForm = { amount: '', orderNo: '' }
      this.showRechargeForm = false
      this.showConsumeForm = false
      this.showRefundForm = true
    },
    closeRefundForm() {
      this.showRefundForm = false
      this.currentMember = null
    },
    async handleRefund() {
      if (!this.refundForm.amount || !this.refundForm.orderNo) {
        alert('请填写完整信息')
        return
      }
      if (this.isRefundInvalid()) {
        alert('退款金额超出可退范围')
        return
      }
      try {
        await api.refund({
          memberId: this.currentMember.id,
          amount: parseFloat(this.refundForm.amount),
          orderNo: this.refundForm.orderNo
        })
        alert('退款成功！赠送金额不可提现，已退还本金部分')
        this.closeRefundForm()
        this.loadMembers()
      } catch (e) {
        alert('退款失败：' + e.message)
      }
    },
    isRefundInvalid() {
      if (!this.refundForm.amount || !this.currentMember) return false
      const amount = parseFloat(this.refundForm.amount)
      const principalBalance = parseFloat(this.currentMember.principalBalance)
      return amount > principalBalance || amount <= 0
    }
  }
}
</script>

<style scoped>
.card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
h2 {
  margin-bottom: 20px;
  color: #333;
}
.create-form {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #eee;
}
.recharge-form {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px;
  background: #e8f5e9;
  border-radius: 8px;
}
.recharge-form h4 {
  margin: 0;
  color: #2e7d32;
}
.btn-success {
  background: #27ae60;
  color: white;
}
.btn-warning {
  background: #f39c12;
  color: white;
}
.btn-danger {
  background: #e74c3c;
  color: white;
}
.refund-form {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 24px;
  padding: 16px;
  background: #f8d7da;
  border-radius: 8px;
}
.refund-form h4 {
  margin: 0;
  color: #721c24;
}
.refund-note {
  padding: 6px 12px;
  background: #fff;
  border-radius: 4px;
}
.refund-note small {
  color: #721c24;
}
.refund-limit {
  padding: 6px 16px;
  background: #fff3cd;
  border-radius: 4px;
  font-size: 13px;
}
.limit-amount {
  color: #856404;
  font-weight: 600;
}
.refund-check {
  padding: 6px 12px;
  background: #d4edda;
  border-radius: 4px;
}
.refund-check.error {
  background: #f8d7da;
}
.refund-check small {
  font-size: 12px;
}
.consume-form {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 24px;
  padding: 16px;
  background: #fff3cd;
  border-radius: 8px;
}
.consume-form h4 {
  margin: 0;
  color: #856404;
}
.deduction-rule {
  padding: 6px 12px;
  background: #fff;
  border-radius: 4px;
}
.deduction-rule small {
  color: #856404;
}
.deduction-preview {
  padding: 8px 16px;
  background: #fff;
  border-radius: 4px;
  font-size: 13px;
}
.preview-row {
  display: flex;
  gap: 20px;
}
.preview-row span:first-child {
  color: #f39c12;
  font-weight: 600;
}
.preview-row span:last-child {
  color: #27ae60;
  font-weight: 600;
}
.input {
  padding: 10px 16px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  flex: 1;
  max-width: 200px;
}
.input:focus {
  outline: none;
  border-color: #667eea;
}
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}
.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}
.btn-primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}
.btn-small {
  padding: 6px 12px;
  background: #667eea;
  color: white;
  font-size: 12px;
}
.table-container {
  overflow-x: auto;
}
.table {
  width: 100%;
  border-collapse: collapse;
}
.table th, .table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}
.table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #666;
}
.table tr:hover {
  background: #f8f9fa;
}
.amount {
  font-weight: 600;
}
.principal { color: #27ae60; }
.gift { color: #f39c12; }
.frozen { color: #e74c3c; }
.level-badge {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  background: #e3f2fd;
  color: #1976d2;
}
.empty {
  text-align: center;
  color: #999;
  padding: 40px !important;
}
</style>
