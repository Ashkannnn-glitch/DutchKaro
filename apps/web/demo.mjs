import {split, crossed} from './split.mjs'
const dinner = split(160000, 4)
console.log('Dinner for four, INR 1600')
console.log('Personal expense (INR)', dinner.expense / 100)
console.log('To receive (INR)', dinner.receive / 100)
console.log('INR 200 collection alert:', crossed(0, dinner.receive, 20000))
