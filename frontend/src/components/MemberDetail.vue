<template>
  <div class="member-detail">
    <button @click="$router.back()" class="btn btn-back">← 返回</button>
    
    <div v-if="member" class="profile-card card">
      <div class="profile-header">
        <div class="avatar">{{ member.name.charAt(0) }}</div>
        <div class="profile-info">
          <h2>{{ member.name }}</h2>
          <p>{{ member.phone }}</p>
          <span class="level-badge large">{{ getLevelName(member.level) }}会员</span>
        </div>
      </div>
      
      <div class="balance-grid">
        <div class="balance-item">
          <div class="balance-label">本金余额</div>
          <div class="balance-value principal">¥{{ member.principalBalance }}</div>
        </div>
        <div class="balance-item">
          <div class="balance-label">赠送余额</div>
          <div class="balance-value gift">¥{{ member.giftBalance }}</div>
        </div>
        <div class="balance-item">
          <div class="balance-label">冻结余额</div>
          <div class="balance-value frozen">¥{{ member.frozenBalance }}</div>
        </div>
        <div class="balance-item">
          <div class="balance-label">累计消费</div>
          <div class="balance-value total">¥{{ member.totalConsumeAmount }}</div>
        </div>
      </div>
    </div>

    <div class="actions-card card">
      <h3>操作</h3>
      <div class="action-forms">
        <div class="form-group">
          <h4>充值</h4>
          <input v-model="recharge.amount" type="number" placeholder="金额" class="input">
          <button @click="handleRecharge" class="btn btn-success">充值</button>
        </div>
        
        <div class="form-group">
          <h4>消费扣款</h4>
          <div class="deduction-info">
            <small>扣款顺序：优先赠送余额 → 再扣本金余额</small>
          </div>
          <input v-model="consume.amount" type="number" placeholder="消费金额" class="input">
          <input v-model="consume.orderNo" placeholder="订单号" class="input">
          <div v-if="consume.amount && member" class="deduction-preview">
            <div class="preview-title">扣款预览：</div>
            <div class="preview-item">
              <span>赠送余额扣：</span>
              <span class="gift">¥{{ getGiftDeduct() }}</span>
            </div>
            <div class="preview-item">
              <span>本金余额扣：</span>
              <span class="principal">¥{{ getPrincipalDeduct() }}</span>
            </div>
          </div>
          <button @click="handleConsume" class="btn btn-warning">确认消费</button>
        </div>
        
        <div class="form-group">
          <h4>退款处理</h4>
          <div class="refund-rule">
            <small>⚠️ 赠送金额不可提现，仅可退还本金余额部分</small>
          </div>
          <div class="refund-available">
            <span>可退金额：</span>
            <span class="available-amount">¥{{ member?.principalBalance || 0 }}</span>
          </div>
          <input v-model="refund.amount" type="number" placeholder="退款金额" class="input">
          <input v-model="refund.orderNo" placeholder="原订单号" class="input">
          <div v-if="refund.amount && member" class="refund-validate" :class="{ invalid: isRefundInvalid() }">
            <small v-if="isRefundInvalid()">❌ 超出可退金额范围</small>
            <small v-else>✅ 退款金额在可退范围内</small>
          </div>
          <button @click="handleRefund" class="btn btn-danger" :disabled="isRefundInvalid()">确认退款</button>
        </div>
        
        <div class="form-group">
          <h4>冻结</h4>
          <input v-model="freeze.amount" type="number" placeholder="金额" class="input">
          <button @click="handleFreeze" class="btn btn-secondary">冻结</button>
        </div>
      </div>
    </div>

    <div class="transactions-card card">
      <div class="card-header">
        <h3>📋 交易流水记录</h3>
        <span class="record-count">共 {{ transactions.length }} 条记录</span>
      </div>
      <div v-if="transactions.length === 0" class="empty-state">
        <div class="empty-icon">📝</div>
        <p>暂无交易流水记录</p>
        <small>进行充值、消费等操作后会在此显示流水凭证</small>
      </div>
      <div v-else class="table-container">
        <table class="table">
          <thead>
            <tr>
              <th>时间</th>
              <th>交易类型</th>
              <th>关联订单</th>
              <th>变动金额</th>
              <th>本金变动</th>
              <th>赠送变动</th>
              <th>冻结变动</th>
              <th>备注说明</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="tx in transactions" :key="tx.id" class="tx-row">
              <td class="tx-time">{{ formatTime(tx.createTime) }}</td>
              <td><span :class="['tx-badge', tx.transactionType.toLowerCase()]">{{ getTxTypeName(tx.transactionType) }}</span></td>
              <td class="tx-order">{{ tx.orderNo || '-' }}</td>
              <td class="tx-amount" :class="tx.transactionType === 'RECHARGE' ? 'positive' : 'negative'">
                {{ tx.transactionType === 'RECHARGE' ? '+' : '-' }}¥{{ tx.amount }}
              </td>
              <td class="tx-principal">
                <span v-if="tx.principalAmount > 0" class="positive">+¥{{ tx.principalAmount }}</span>
                <span v-else-if="tx.principalAmount < 0" class="negative">-¥{{ Math.abs(tx.principalAmount) }}</span>
                <span v-else class="neutral">-</span>
              </td>
              <td class="tx-gift">
                <span v-if="tx.giftAmount > 0" class="positive">+¥{{ tx.giftAmount }}</span>
                <span v-else-if="tx.giftAmount < 0" class="negative">-¥{{ Math.abs(tx.giftAmount) }}</span>
                <span v-else class="neutral">-</span>
              </td>
              <td class="tx-frozen">
                <span v-if="tx.frozenAmount > 0" class="negative">+¥{{ tx.frozenAmount }}</span>
                <span v-else class="neutral">-</span>
              </td>
              <td class="tx-desc">{{ tx.description }}</td>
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
  name: 'MemberDetail',
  data() {
    return {
      member: null,
      transactions: [],
      recharge: { amount: '' },
      consume: { amount: '', orderNo: '' },
      refund: { amount: '', orderNo: '' },
      freeze: { amount: '' }
    }
  },
  mounted() {
    this.loadMember()
    this.loadTransactions()
  },
  methods: {
    async loadMember() {
      const res = await api.getMember(this.$route.params.id)
      this.member = res.data.data
    },
    async loadTransactions() {
      const res = await api.getTransactions(this.$route.params.id)
      this.transactions = res.data.data
    },
    async handleRecharge() {
      if (!this.recharge.amount) return
      await api.recharge({ memberId: this.member.id, amount: parseFloat(this.recharge.amount) })
      this.recharge.amount = ''
      this.refresh()
    },
    async handleConsume() {
      if (!this.consume.amount || !this.consume.orderNo) return
      await api.consume({ 
        memberId: this.member.id, 
        amount: parseFloat(this.consume.amount),
        orderNo: this.consume.orderNo
      })
      this.consume = { amount: '', orderNo: '' }
      this.refresh()
    },
    async handleRefund() {
      if (!this.refund.amount || !this.refund.orderNo) return
      await api.refund({ 
        memberId: this.member.id, 
        amount: parseFloat(this.refund.amount),
        orderNo: this.refund.orderNo
      })
      this.refund = { amount: '', orderNo: '' }
      this.refresh()
    },
    async handleFreeze() {
      if (!this.freeze.amount) return
      await api.freeze({ memberId: this.member.id, amount: parseFloat(this.freeze.amount) })
      this.freeze.amount = ''
      this.refresh()
    },
    refresh() {
      this.loadMember()
      this.loadTransactions()
    },
    getLevelName(level) {
      const levels = { 1: '普通', 2: '银卡', 3: '金卡', 4: '钻石' }
      return levels[level] || '未知'
    },
    getTxTypeName(type) {
      const types = { RECHARGE: '充值', CONSUME: '消费', REFUND: '退款', FREEZE: '冻结' }
      return types[type] || type
    },
    formatTime(time) {
      return new Date(time).toLocaleString()
    },
    getGiftDeduct() {
      if (!this.consume.amount || !this.member) return 0
      const amount = parseFloat(this.consume.amount)
      const giftBalance = parseFloat(this.member.giftBalance)
      return Math.min(amount, giftBalance).toFixed(2)
    },
    getPrincipalDeduct() {
      if (!this.consume.amount || !this.member) return 0
      const amount = parseFloat(this.consume.amount)
      const giftBalance = parseFloat(this.member.giftBalance)
      return Math.max(0, amount - giftBalance).toFixed(2)
    },
    isRefundInvalid() {
      if (!this.refund.amount || !this.member) return false
      const refundAmount = parseFloat(this.refund.amount)
      const principalBalance = parseFloat(this.member.principalBalance)
      return refundAmount > principalBalance || refundAmount <= 0
    }
  }
}
</script>

<style scoped>
.btn-back {
  background: white;
  color: #666;
  border: 1px solid #ddd;
  margin-bottom: 20px;
}
.card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 24px;
}
.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: bold;
}
.profile-info h2 {
  margin: 0 0 8px 0;
}
.profile-info p {
  color: #666;
  margin: 0 0 12px 0;
}
.level-badge.large {
  padding: 6px 16px;
  font-size: 14px;
}
.level-badge {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  background: #e3f2fd;
  color: #1976d2;
}
.balance-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.balance-item {
  text-align: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}
.balance-label {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
}
.balance-value {
  font-size: 24px;
  font-weight: bold;
}
.balance-value.principal { color: #27ae60; }
.balance-value.gift { color: #f39c12; }
.balance-value.frozen { color: #e74c3c; }
.balance-value.total { color: #667eea; }
h3 {
  margin: 0 0 20px 0;
  color: #333;
}
h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #666;
}
.action-forms {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}
.form-group {
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}
.input {
  width: 100%;
  padding: 10px;
  margin-bottom: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
}
.btn {
  width: 100%;
  padding: 10px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}
.btn-success { background: #27ae60; color: white; }
.btn-warning { background: #f39c12; color: white; }
.btn-danger { background: #e74c3c; color: white; }
.btn-secondary { background: #95a5a6; color: white; }
.deduction-info {
  margin-bottom: 12px;
  padding: 8px 12px;
  background: #fff3cd;
  border-radius: 4px;
}
.deduction-info small {
  color: #856404;
  font-size: 12px;
}
.deduction-preview {
  margin: 12px 0;
  padding: 12px;
  background: #e8f5e9;
  border-radius: 6px;
}
.preview-title {
  font-weight: 600;
  color: #2e7d32;
  margin-bottom: 8px;
  font-size: 13px;
}
.preview-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  padding: 4px 0;
}
.preview-item .gift { color: #f39c12; font-weight: 600; }
.preview-item .principal { color: #27ae60; font-weight: 600; }
.refund-rule {
  margin-bottom: 12px;
  padding: 8px 12px;
  background: #f8d7da;
  border-radius: 4px;
}
.refund-rule small {
  color: #721c24;
  font-size: 12px;
}
.refund-available {
  display: flex;
  justify-content: space-between;
  padding: 8px 12px;
  background: #fff3cd;
  border-radius: 4px;
  margin-bottom: 12px;
  font-size: 13px;
}
.available-amount {
  color: #856404;
  font-weight: 600;
}
.refund-validate {
  padding: 6px 12px;
  border-radius: 4px;
  margin-bottom: 12px;
  background: #d4edda;
}
.refund-validate.invalid {
  background: #f8d7da;
}
.refund-validate small {
  font-size: 12px;
}
.refund-validate.invalid small {
  color: #721c24;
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
  font-size: 13px;
}
.table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #666;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.card-header h3 {
  margin: 0;
}
.record-count {
  font-size: 13px;
  color: #666;
  background: #f8f9fa;
  padding: 4px 12px;
  border-radius: 12px;
}
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}
.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}
.empty-state p {
  margin: 0 0 8px 0;
  font-size: 16px;
}
.empty-state small {
  font-size: 13px;
}
.tx-row:hover {
  background: #f8f9fa;
}
.tx-time {
  color: #666;
  font-size: 12px;
}
.tx-order {
  font-family: monospace;
  color: #666;
}
.tx-badge {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}
.tx-badge.recharge { background: #d4edda; color: #155724; }
.tx-badge.consume { background: #fff3cd; color: #856404; }
.tx-badge.refund { background: #f8d7da; color: #721c24; }
.tx-badge.freeze { background: #e2e3e5; color: #383d41; }
.tx-amount {
  font-weight: 600;
}
.tx-amount.positive { color: #27ae60; }
.tx-amount.negative { color: #e74c3c; }
.positive { color: #27ae60; font-weight: 500; }
.negative { color: #e74c3c; font-weight: 500; }
.neutral { color: #999; }
.tx-desc {
  color: #666;
  font-size: 12px;
}
</style>
