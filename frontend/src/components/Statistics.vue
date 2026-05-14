<template>
  <div class="statistics">
    <h2>统计数据</h2>
    
    <div class="stats-grid">
      <div class="stat-card card">
        <div class="stat-icon">👥</div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.memberCount || 0 }}</div>
          <div class="stat-label">会员总数</div>
        </div>
      </div>
      
      <div class="stat-card card">
        <div class="stat-icon">💰</div>
        <div class="stat-content">
          <div class="stat-value">¥{{ stats.totalRecharge || 0 }}</div>
          <div class="stat-label">总充值金额</div>
        </div>
      </div>
      
      <div class="stat-card card">
        <div class="stat-icon">🛒</div>
        <div class="stat-content">
          <div class="stat-value">¥{{ stats.totalConsume || 0 }}</div>
          <div class="stat-label">总消费金额</div>
        </div>
      </div>
      
      <div class="stat-card card">
        <div class="stat-icon">↩️</div>
        <div class="stat-content">
          <div class="stat-value">¥{{ stats.totalRefund || 0 }}</div>
          <div class="stat-label">总退款金额</div>
        </div>
      </div>
    </div>

    <div class="card">
      <h3>会员等级分布</h3>
      <div class="level-distribution">
        <div v-for="rule in stats.levelRules || []" :key="rule.level" class="level-item">
          <div class="level-header">
            <span class="level-badge">{{ rule.levelName }}</span>
            <span class="level-count">{{ (stats.levelDistribution && stats.levelDistribution[rule.level]) || 0 }}人</span>
          </div>
          <div class="level-info">
            <span>升级门槛: ¥{{ rule.threshold }}</span>
            <span>赠送比例: {{ (rule.rechargeGiftRate * 100).toFixed(0) }}%</span>
          </div>
        </div>
      </div>
    </div>

    <div class="card">
      <h3>快速操作</h3>
      <div class="quick-actions">
        <div class="action-card" v-for="member in members" :key="member.id">
          <div class="action-member-info">
            <div class="member-avatar">{{ member.name.charAt(0) }}</div>
            <div class="member-details">
              <div class="member-name">{{ member.name }}</div>
              <div class="member-level"><span class="level-badge-small">{{ getLevelName(member.level) }}</span></div>
            </div>
          </div>
          <div class="action-buttons">
            <input v-model.number="rechargeAmounts[member.id]" type="number" placeholder="充值" class="input-small">
            <button @click="quickRecharge(member)" class="btn btn-small btn-success">充</button>
            <input v-model.number="consumeAmounts[member.id]" type="number" placeholder="消费" class="input-small">
            <input v-model="consumeOrderNos[member.id]" placeholder="订单号" class="input-small order-input">
            <button @click="quickConsume(member)" class="btn btn-small btn-warning">扣</button>
            <input v-model.number="refundAmounts[member.id]" type="number" placeholder="退款" class="input-small">
            <input v-model="refundOrderNos[member.id]" placeholder="原单号" class="input-small order-input">
            <button @click="quickRefund(member)" class="btn btn-small btn-danger" :disabled="parseFloat(refundAmounts[member.id]) > parseFloat(member.principalBalance)">退</button>
            <button @click="goToDetail(member.id)" class="btn btn-small">详情</button>
          </div>
        </div>
        <div v-if="members.length === 0" class="empty-actions">
          暂无会员，请先开户
        </div>
      </div>
    </div>

    <div class="card">
      <div class="card-header">
        <h3>📊 全局交易流水</h3>
        <span class="record-count">共 {{ allTransactions.length }} 条记录</span>
      </div>
      <div v-if="allTransactions.length === 0" class="empty-state">
        <div class="empty-icon">📝</div>
        <p>暂无全局交易流水记录</p>
        <small>所有会员的充值、消费、退款等操作都会在此显示完整流水凭证</small>
      </div>
      <div v-else class="table-container">
        <table class="table">
          <thead>
            <tr>
              <th>时间</th>
              <th>会员</th>
              <th>类型</th>
              <th>订单号</th>
              <th>金额</th>
              <th>本金</th>
              <th>赠送</th>
              <th>冻结</th>
              <th>备注</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="tx in allTransactions" :key="tx.id" class="tx-row">
              <td class="tx-time">{{ formatTime(tx.createTime) }}</td>
              <td class="tx-member">{{ getMemberName(tx.memberId) }}</td>
              <td><span :class="['tx-badge', tx.transactionType.toLowerCase()]">{{ getTxTypeName(tx.transactionType) }}</span></td>
              <td class="tx-order">{{ tx.orderNo || '-' }}</td>
              <td class="tx-amount" :class="tx.transactionType === 'RECHARGE' ? 'positive' : 'negative'">
                {{ tx.transactionType === 'RECHARGE' ? '+' : '-' }}¥{{ tx.amount }}
              </td>
              <td>
                <span v-if="tx.principalAmount > 0" class="positive">+¥{{ tx.principalAmount }}</span>
                <span v-else-if="tx.principalAmount < 0" class="negative">-¥{{ Math.abs(tx.principalAmount) }}</span>
                <span v-else class="neutral">-</span>
              </td>
              <td>
                <span v-if="tx.giftAmount > 0" class="positive">+¥{{ tx.giftAmount }}</span>
                <span v-else-if="tx.giftAmount < 0" class="negative">-¥{{ Math.abs(tx.giftAmount) }}</span>
                <span v-else class="neutral">-</span>
              </td>
              <td>
                <span v-if="tx.frozenAmount > 0" class="negative">+¥{{ tx.frozenAmount }}</span>
                <span v-else class="neutral">-</span>
              </td>
              <td class="tx-desc">{{ tx.description }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div class="card">
      <h3>系统说明</h3>
      <div class="system-info">
        <ul>
          <li>✅ 会员账户区分本金余额、赠送余额、冻结余额</li>
          <li>✅ 充值时根据会员等级自动赠送相应比例金额</li>
          <li>✅ 消费时优先扣除赠送余额，再扣本金余额</li>
          <li>✅ 退款时只能退还本金部分，赠送金额不可提现</li>
          <li>✅ 支持异常交易冻结余额功能</li>
          <li>✅ 累计消费达到阈值自动升级会员等级</li>
          <li>✅ 同一订单号重复提交会被后端拦截，避免重复扣款</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Statistics',
  data() {
    return {
      stats: {},
      members: [],
      allTransactions: [],
      rechargeAmounts: {},
      consumeAmounts: {},
      consumeOrderNos: {},
      refundAmounts: {},
      refundOrderNos: {}
    }
  },
  mounted() {
    this.loadStatistics()
    this.loadMembers()
    this.loadAllTransactions()
  },
  methods: {
    async loadStatistics() {
      const res = await api.getStatistics()
      this.stats = res.data.data
    },
    async loadMembers() {
      const res = await api.getAllMembers()
      this.members = res.data.data
      this.members.forEach(m => {
        this.$set(this.rechargeAmounts, m.id, '')
        this.$set(this.consumeAmounts, m.id, '')
        this.$set(this.consumeOrderNos, m.id, '')
        this.$set(this.refundAmounts, m.id, '')
        this.$set(this.refundOrderNos, m.id, '')
      })
    },
    getLevelName(level) {
      const levels = { 1: '普通', 2: '银卡', 3: '金卡', 4: '钻石' }
      return levels[level] || '未知'
    },
    async loadAllTransactions() {
      const res = await api.getAllTransactions()
      this.allTransactions = res.data.data
    },
    getMemberName(memberId) {
      const member = this.members.find(m => m.id === memberId)
      return member ? member.name : memberId.substr(0, 8) + '...'
    },
    getTxTypeName(type) {
      const types = { RECHARGE: '充值', CONSUME: '消费', REFUND: '退款', FREEZE: '冻结' }
      return types[type] || type
    },
    formatTime(time) {
      return new Date(time).toLocaleString()
    },
    async quickRecharge(member) {
      const amount = this.rechargeAmounts[member.id]
      if (!amount) {
        alert('请输入充值金额')
        return
      }
      try {
        await api.recharge({
          memberId: member.id,
          amount: amount
        })
        alert('充值成功！')
        this.rechargeAmounts[member.id] = ''
        this.loadStatistics()
        this.loadMembers()
        this.loadAllTransactions()
      } catch (e) {
        alert('充值失败：' + e.message)
      }
    },
    async quickConsume(member) {
      const amount = this.consumeAmounts[member.id]
      const orderNo = this.consumeOrderNos[member.id]
      if (!amount || !orderNo) {
        alert('请输入消费金额和订单号')
        return
      }
      try {
        await api.consume({
          memberId: member.id,
          amount: amount,
          orderNo: orderNo
        })
        alert('消费成功！扣款顺序：赠送余额优先，本金后补')
        this.consumeAmounts[member.id] = ''
        this.consumeOrderNos[member.id] = ''
        this.loadStatistics()
        this.loadMembers()
        this.loadAllTransactions()
      } catch (e) {
        alert('消费失败：' + e.message)
      }
    },
    async quickRefund(member) {
      const amount = this.refundAmounts[member.id]
      const orderNo = this.refundOrderNos[member.id]
      if (!amount || !orderNo) {
        alert('请输入退款金额和原订单号')
        return
      }
      if (amount > parseFloat(member.principalBalance)) {
        alert('退款金额不能超过本金余额，赠送金额不可提现')
        return
      }
      try {
        await api.refund({
          memberId: member.id,
          amount: amount,
          orderNo: orderNo
        })
        alert('退款成功！已从本金余额扣除，赠送金额不可提现')
        this.refundAmounts[member.id] = ''
        this.refundOrderNos[member.id] = ''
        this.loadStatistics()
        this.loadMembers()
        this.loadAllTransactions()
      } catch (e) {
        alert('退款失败：' + e.message)
      }
    },
    goToDetail(id) {
      this.$router.push(`/member/${id}`)
    }
  }
}
</script>

<style scoped>
h2 {
  margin-bottom: 24px;
  color: #333;
}
h3 {
  margin: 0 0 20px 0;
  color: #333;
}
.card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-icon {
  font-size: 40px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  font-size: 14px;
  color: #666;
}
.level-distribution {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}
.level-item {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}
.level-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.level-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}
.level-count {
  font-weight: bold;
  color: #333;
}
.level-info {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #666;
}
.system-info {
  color: #666;
  line-height: 2;
}
.system-info ul {
  margin: 0;
  padding-left: 20px;
}
.system-info li {
  margin-bottom: 8px;
}
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.action-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s;
}
.action-card:hover {
  background: #e9ecef;
}
.action-member-info {
  display: flex;
  align-items: center;
  gap: 12px;
}
.member-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: bold;
}
.member-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.member-name {
  font-weight: 600;
  color: #333;
}
.level-badge-small {
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 11px;
  background: #e3f2fd;
  color: #1976d2;
}
.action-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
}
.input-small {
  width: 80px;
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 13px;
}
.input-small.order-input {
  width: 100px;
}
.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}
.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.btn-small {
  padding: 6px 12px;
  background: #667eea;
  color: white;
  font-size: 12px;
}
.btn-success {
  background: #27ae60;
  color: white;
}
.empty-actions {
  text-align: center;
  padding: 30px;
  color: #999;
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
.tx-row:hover {
  background: #f8f9fa;
}
.tx-time {
  color: #666;
  font-size: 12px;
}
.tx-member {
  font-weight: 500;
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
.btn-warning { background: #f39c12; color: white; }
.btn-danger { background: #e74c3c; color: white; }
</style>
