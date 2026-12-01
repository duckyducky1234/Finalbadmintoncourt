/* Frontend adapter: the future Java API is never replaced by demo data implicitly. */
(() => {
  'use strict';
  const base=document.querySelector('meta[name="ducky-base"]')?.content||'';
  let mode=new URLSearchParams(location.search).get('demo')==='1'?'demo':sessionStorage.getItem('ducky.mode')==='demo'?'demo':'live';
  if(mode==='demo')sessionStorage.setItem('ducky.mode','demo');
  let serverOffset=0;
  const routes={getSession:['GET','/api/account'],getConfig:['GET','/api/config'],getSchedule:['GET','/api/schedule'],getBookings:['GET','/api/bookings'],getWallet:['GET','/api/wallet'],getTicket:['GET','/api/ticket'],login:['POST','/api/auth/login'],logout:['POST','/api/auth/logout'],register:['POST','/api/auth/register'],getPendingRegistration:['GET','/api/auth/verification'],verifyEmail:['POST','/api/auth/verify-email'],resendVerification:['POST','/api/auth/resend'],holdBooking:['POST','/api/bookings/hold'],payBooking:['POST','/api/bookings/pay'],createTopup:['POST','/api/wallet/topups'],reportTopup:['POST','/api/wallet/topups/report'],createWithdrawal:['POST','/api/wallet/withdrawals']};
  async function call(name,...args) {
    if(mode==='demo')return window.DuckyDemo.call(name,...args);
    if(name==='useDemoAccount')throw new Error('Hãy bật bản trải nghiệm trước khi dùng tài khoản mẫu.');
    const [method,path]=routes[name];const url=new URL(base+path,location.origin);
    let payload=args[0];
    if(name==='getSchedule')url.searchParams.set('date',payload);
    if(name==='getTicket')url.searchParams.set('id',payload);
    if(['payBooking','reportTopup'].includes(name))payload={id:payload};
    if(name==='createTopup')payload={amount:payload};
    const headers={'Accept':'application/json'};
    const options={method,headers,credentials:'same-origin'};
    if(method!=='GET'){
      headers['Content-Type']='application/json';
      const token=document.querySelector('meta[name="csrf-token"]')?.content;
      if(token)headers['X-CSRF-Token']=token;
      options.body=JSON.stringify(payload||{});
    }
    let response;
    try { response=await fetch(url,options); } catch(_){throw new Error('Không thể kết nối máy chủ. Vui lòng thử lại.');}
    if(!response.headers.get('Content-Type')?.includes('application/json'))throw new Error('Frontend chưa kết nối backend. Bạn có thể bật bản trải nghiệm để xem giao diện.');
    const data=await response.json();
    if(!response.ok||data.success===false){const error=new Error(data.message||'Không thể thực hiện thao tác.');error.code=data.code;throw error;}
    const result=data.data??data;
    if(result?.serverNow)serverOffset=Date.parse(result.serverNow)-Date.now();
    if(method!=='GET')document.dispatchEvent(new CustomEvent('ducky:data-changed'));
    if(['login','logout','verifyEmail'].includes(name))document.dispatchEvent(new CustomEvent('ducky:session-changed'));
    return result;
  }
  const api={get mode(){return mode;},get base(){return base;},now:()=>Date.now()+serverOffset,
    enableDemo(){mode='demo';sessionStorage.setItem('ducky.mode','demo');document.dispatchEvent(new CustomEvent('ducky:modechanged',{bubbles:true}));},
    disableDemo(){mode='live';sessionStorage.removeItem('ducky.mode');document.dispatchEvent(new CustomEvent('ducky:modechanged',{bubbles:true}));}
  };
  Object.keys(routes).concat('useDemoAccount').forEach(name=>api[name]=(...args)=>call(name,...args));
  if(mode==='demo')window.DuckyDemo.applyScene(new URLSearchParams(location.search).get('scene'));
  window.DuckyAPI=api;
})();
