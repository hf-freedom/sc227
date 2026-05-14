import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8004/api/member'
})

export default {
  createMember(data) {
    return api.post('/create', data)
  },
  getMember(id) {
    return api.get(`/${id}`)
  },
  getAllMembers() {
    return api.get('/list')
  },
  recharge(data) {
    return api.post('/recharge', data)
  },
  consume(data) {
    return api.post('/consume', data)
  },
  refund(data) {
    return api.post('/refund', data)
  },
  freeze(data) {
    return api.post('/freeze', data)
  },
  getTransactions(id) {
    return api.get(`/${id}/transactions`)
  },
  getAllTransactions() {
    return api.get('/transactions/all')
  },
  getStatistics() {
    return api.get('/statistics')
  }
}
