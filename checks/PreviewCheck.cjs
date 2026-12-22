const fs=require('fs'),assert=require('assert')
const code=fs.readFileSync('LichDatViet.html','utf8').split('<script>')[1].split('</script>')[0]
global.document={body:{style:{}},querySelector:()=>({})};global.scrollTo=()=>{};global.setInterval=()=>{}
eval(code+`
for(moon of [true,false]){
 let cursor=min
 for(let y=moon?1899:1900;y<=2100;y++){
  for(let m of yearMonths(y)){
   assert.equal(cursor,Math.max(min,m.start))
   cursor=Math.min(max,m.end)+1
  }
 }
 assert.equal(cursor,max+1)
 for(let j of [min,max,today(),Date.UTC(2025,6,25)/86400000]){
   view(1,j);assert.equal(day,j)
   assert.equal(app.innerHTML.includes('aria-current="date"'),j===today())
   assert(app.innerHTML.endsWith('Cài đặt</button>'))
   view(2,j);assert.equal(day,j)
   view(0,j);pick();settings();holidays()
 }
}
moon=true;view(2,Date.UTC(2025,6,25)/86400000);assert(app.innerHTML.includes('Tháng 6 nhuận'))
view(1);moon=false;home();assert.equal(solar(day)[0],25)
day=Date.UTC(2026,11,22)/86400000
moon=false
let active=false,pressed='false'
document.getElementById=id=>id==='speaker'?{setAttribute(name,value){if(name==='aria-pressed')pressed=value}}:null
global.window=global
global.SpeechSynthesisUtterance=class{constructor(text){this.text=text}}
global.speechSynthesis={getVoices:()=>[{lang:'vi-VN',localService:false}],speak(u){assert(u.voice.localService);active=true},cancel(){active=false}}
global.scrollY=210;global.scrollTo=(x,y)=>global.scrollY=y
home(day+1);assert.equal(scrollY,210)
view(1);assert.equal(scrollY,210)
assert(app.innerHTML.includes('Đọc lịch')&&!app.innerHTML.includes('Micro')&&!app.innerHTML.includes('<input'))
let before=app.innerHTML
toggleVoice();assert(!active);assert.equal(pressed,'false')
speechSynthesis.getVoices=()=>[{lang:'vi-VN',localService:false},{lang:'vi-VN',localService:true}]
toggleVoice();assert(active);assert.equal(pressed,'true');assert.equal(app.innerHTML,before)
toggleVoice();assert(!active);assert.equal(pressed,'false')
settings();global.scrollY=375;set(2,1);assert.equal(scrollY,375)
home();assert.equal(scrollY,210)
for (const size of [0,1,2]) for (const font of [0,1]) for(moon of [true,false]){
 prefs=[size,font,0]
 view(1,Date.UTC(2026,11,22)/86400000)
 assert.equal((app.innerHTML.match(/data-week=/g)||[]).length,moon?30:31)
 assert.equal((app.innerHTML.match(/aria-current="date"/g)||[]).length,[1,2,3].every(i=>(moon?lunar:solar)(day)[i]===(moon?lunar:solar)(today())[i])?1:0)
 assert(app.innerHTML.includes('<span>CN</span>'))
 assert(!app.innerHTML.includes('class="list"'))
}
console.log('Preview checks passed')
`)
