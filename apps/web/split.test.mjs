import test from 'node:test'
import assert from 'node:assert/strict'
import {split, crossed} from './split.mjs'
test('dinner for four', () => assert.deepEqual(split(160000,4),
  {shares:[40000,40000,40000,40000], expense:40000, receive:120000}))
test('remainder', () => assert.deepEqual(split(100,3).shares,[34,33,33]))
test('conserves every paisa', () => {
  for(let n=2;n<=100;n++) for(const amount of [1,99,10000,160001]) {
    const bill=split(amount,n)
    assert.equal(bill.shares.reduce((a,b)=>a+b),amount)
    assert.equal(bill.expense+bill.receive,amount)
  }
})
test('reject invalid input', () => {
  for(const args of [[0,2],[-1,2],[1.5,3],[10,1],[10,2.5],[2**53,3]])
    assert.throws(()=>split(...args),RangeError)
})
test('alert at equality or above',()=>{
  assert.equal(crossed(19999,20000,20000),true)
  assert.equal(crossed(0,25000,20000),true)
})
test('no repeated alerts or alerts on repayment',()=>{
  assert.equal(crossed(20000,30000,20000),false)
  assert.equal(crossed(30000,0,20000),false)
})
