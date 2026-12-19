// Run in the Figma Plugin API after verifying the target page is empty.
const page = figma.currentPage;
if (page.id !== '0:1' || page.children.length) throw new Error('Expected the verified empty design page.');
const created = [];
const keep = node => { created.push(node.id); return node; };
const styles = ['Regular', 'Semi Bold', 'Bold'];
await Promise.all(styles.map(style => figma.loadFontAsync({family:'Inter', style})));
const colors = {paper:'F4F1E9',card:'FFFDF6',ink:'17342D',muted:'4D645B',primary:'174A3A',accent:'E3F0DB',border:'B9C6B6',warn:'F9E7BD',white:'FFFFFF',soft:'D4E9DD',danger:'902B25'};
const rgb = hex => ({r:parseInt(hex.slice(0,2),16)/255,g:parseInt(hex.slice(2,4),16)/255,b:parseInt(hex.slice(4,6),16)/255});
const paint = key => [{type:'SOLID',color:rgb(colors[key])}];
const collection=figma.variables.createVariableCollection('Mạch / Giao diện');
created.push(collection.id);
const tokens={};
for(const key of Object.keys(colors)){
  const v=figma.variables.createVariable('color/'+key,collection,'COLOR');
  v.scopes=['FRAME_FILL','SHAPE_FILL','TEXT_FILL','STROKE_COLOR'];
  v.setValueForMode(collection.defaultModeId,rgb(colors[key]));
  tokens[key]=v;
  created.push(v.id);
}
const fill=(node,key)=>{node.fills=key?[figma.variables.setBoundVariableForPaint(paint(key)[0],'color',tokens[key])]:[];};
const stroke=(node,key)=>{node.strokes=[figma.variables.setBoundVariableForPaint(paint(key)[0],'color',tokens[key])];node.strokeWeight=1;};
function box(parent,name,{dir='VERTICAL',width=0,gap=0,pad=0,bg=null,radius=0,border=false,wrap=false}={}){
  const n=keep(figma.createAutoLayout(dir));parent.appendChild(n);n.name=name;
  n.itemSpacing=gap;n.paddingLeft=n.paddingRight=n.paddingTop=n.paddingBottom=pad;
  n.primaryAxisSizingMode='AUTO';n.counterAxisSizingMode='AUTO';
  if(width){n.resize(width,1);n.layoutSizingHorizontal='FIXED';n.layoutSizingVertical='HUG';}
  if(wrap){n.layoutWrap='WRAP';n.counterAxisSpacing=gap;}
  fill(n,bg);n.cornerRadius=radius;if(border)stroke(n,'border');return n;
}
function txt(parent,value,{size=16,bold=false,color='ink',width=0}={}){
  const n=keep(figma.createText());parent.appendChild(n);n.name=value.slice(0,50);
  n.fontName={family:'Inter',style:bold?'Bold':'Regular'};n.fontSize=size;n.characters=value;
  n.lineHeight={unit:'PERCENT',value:size>32?113:146};
  if(width){n.resize(width,Math.max(size*1.5,24));n.textAutoResize='HEIGHT';}
  fill(n,color);return n;
}
const components={};
const shelf=box(page,'00 · Components & tokens',{width:620,pad:24,gap:14,bg:'paper',radius:12});
shelf.x=48;shelf.y=48;
txt(shelf,'Mạch / Thành phần',{size:34,bold:true});
txt(shelf,'Các control ánh xạ sang Button, Badge và Field của shadcn/ui.',{width:550,color:'muted'});
for(const [name,bg,fg,border] of [['Button / Primary','primary','white',false],['Button / Outline','card','ink',true],['Button / Selected','accent','ink',true],['Button / On dark','accent','primary',false],['Badge / Default','accent','ink',false],['Badge / Warning','warn','ink',false]]){
  const n=keep(figma.createComponent());shelf.appendChild(n);n.name=name;
  n.description='Control Mạch cho handoff shadcn/ui. Sửa nhãn qua thuộc tính Label.';
  n.layoutMode='HORIZONTAL';n.primaryAxisSizingMode='AUTO';n.counterAxisSizingMode='AUTO';
  n.paddingLeft=n.paddingRight=12;n.paddingTop=n.paddingBottom=name.startsWith('Badge')?5:11;
  n.cornerRadius=name.startsWith('Badge')?20:8;fill(n,bg);if(border)stroke(n,'border');
  const t=txt(n,name.startsWith('Badge')?'Trạng thái':'Thao tác',{size:14,bold:true,color:fg});
  const key=n.addComponentProperty('Label','TEXT',t.characters);
  t.componentPropertyReferences={characters:key};components[name]=[n,key];
}
const links=[];
function control(parent,label,kind='Outline',to=null){
  const [main,key]=components['Button / '+kind];const i=keep(main.createInstance());parent.appendChild(i);
  i.name=label;i.setProperties({[key]:label});
  if(to)links.push([i,to]);return i;
}
function badge(parent,label,warn=false){
  const [main,key]=components['Badge / '+(warn?'Warning':'Default')];const i=keep(main.createInstance());parent.appendChild(i);i.setProperties({[key]:label});i.name=label;return i;
}
function panel(parent,w,title,{bg='card',pad=22}={}){
  const p=box(parent,title,{width:w,pad,gap:12,bg,radius:12,border:bg==='card'});
  txt(p,title,{size:23,bold:true,color:bg==='primary'?'white':'ink',width:w-pad*2});
  return {p,w:w-pad*2,fg:bg==='primary'?'white':'ink',muted:bg==='primary'?'soft':'muted'};
}
const body=(p,value)=>txt(p.p,value,{width:p.w,color:p.muted});
function actions(p,defs){
  const row=box(p.p,'Thao tác',{dir:'HORIZONTAL',width:p.w,gap:8,wrap:true});
  for(const [label,to,kind] of defs)control(row,label,kind||'Outline',to);
}
function field(p,label,value){
  const f=box(p.p,label,{width:p.w,gap:5});
  txt(f,label,{size:14,bold:true,width:p.w});
  const v=box(f,'Giá trị',{width:p.w,pad:10,bg:'white',radius:8,border:true});
  txt(v,value,{width:p.w-20,size:15});
}
const tabs=[['Tiếp tục','today'],['Minh chứng','evidence'],['Nhận định','assessment'],['Kế hoạch','plan'],['Rà soát','review']];
const titles={today:'Giải thích một ca kiểm thử',evidence:'Minh chứng',scope:'Phạm vi phân tích',pending:'Đang phân tích',assessment:'Nhận định theo căn cứ',timeout:'Phân tích chưa hoàn tất',plan:'Bước tiếp theo',review:'Rà soát quá trình',catalog:'Catalog tiêu chí',privacy:'Dữ liệu và quyền riêng tư',operator:'Vận hành catalog',access:'Truy cập tài khoản',stale:'Nhận định cũ',saved:'Đã lưu kế hoạch'};
const frames={};
function shell(id,width,section,x,y,mobile){
  const f=box(page,id+' · '+titles[section],{width,pad:mobile?16:36,gap:mobile?14:20,bg:'paper'});
  f.x=x;f.y=y;frames[id]=f;
  const inner=width-(mobile?32:72);
  const header=box(f,'Điều hướng chính',{width:inner,dir:mobile?'VERTICAL':'HORIZONTAL',gap:mobile?8:24});
  txt(header,'Mạch',{size:28,bold:true,color:'primary'});
  const menu=box(header,'Mục chính',{width:mobile?inner:900,dir:'HORIZONTAL',gap:8,wrap:true});
  for(const [label,to] of [['Không gian','today'],['Catalog','catalog'],['Dữ liệu','privacy']])control(menu,label,section===to?'Selected':'Outline',mobile?(to==='today'?'m-today':null):to);
  txt(f,section==='today'?'MỤC TIÊU CỦA BẠN':'GIẢI THÍCH MỘT CA KIỂM THỬ',{size:12,bold:true,color:'muted',width:inner});
  txt(f,titles[section],{size:mobile?34:53,bold:true,width:inner});
  txt(f,'Kiểm thử phần mềm · 15 phút hôm nay',{size:15,color:'muted',width:inner});
  if(!['catalog','privacy','access','operator'].includes(section)){
    const row=box(f,'Các mục của workspace',{width:inner,dir:'HORIZONTAL',gap:7,wrap:true});
    for(const [label,to] of tabs)control(row,label,to===section?'Selected':'Outline',mobile?(['today','evidence','assessment','plan'].includes(to)?'m-'+to:null):to);
  }
  const left=mobile?inner:Math.round(inner*.61),right=mobile?inner:inner-left-20;
  const area=box(f,'Nội dung',{width:inner,dir:mobile?'VERTICAL':'HORIZONTAL',gap:16});
  const a=box(area,'Luồng chính',{width:left,gap:14}), z=box(area,'Chi tiết và bước tiếp',{width:right,gap:14});
  return {a,z,left,right};
}
const proof='Bài test gửi 0 và kỳ vọng bị từ chối. Nếu kiểm tra biên dưới dùng < 0, assertion sẽ thất bại.';
function populate(section,{a,z,left,right},mobile){
  const go=id=>mobile?'m-'+id:id;
  const detail=(title,lines)=>{const p=panel(z,right,title);for(const l of lines)body(p,l);return p;};
  if(section==='today'||section==='saved'){
    const lead=panel(a,left,section==='saved'?'Kế hoạch đã lưu':'Tiếp tục từ lần trước');
    body(lead,'Bạn đang giải thích cách một ca kiểm thử phát hiện lỗi ở biên dưới.');badge(lead.p,'Mục tiêu đang mở');
    const evidence=panel(a,left,'Minh chứng đang dùng');body(evidence,proof);badge(evidence.p,'Phiên bản 8');
    const aside=panel(z,right,'Bước tiếp theo',{bg:'primary'});body(aside,'Bổ sung một câu về phạm vi assertion chưa kiểm tra.');body(aside,'Dự kiến 15 phút · có thể chỉnh trước khi lưu.');
    actions(aside,[[section==='saved'?'Ghi kết quả':'Xem và chỉnh bước',section==='saved'?'review':go('plan'),'On dark']]);
    detail('Căn cứ gần nhất',['SWE-TST-02 · Kiểm thử biên dưới','Xem từng điều kiện và phiên bản đã dùng.']);
  } else if(section==='evidence'){
    const p=panel(a,left,'Ghi minh chứng');field(p,'Loại nguồn','Minh chứng kỹ thuật');field(p,'Nội dung',proof);field(p,'Đóng góp của bạn','Tự viết ca kiểm thử biên dưới');
    actions(p,[['Lưu phiên bản',null],['Chọn phạm vi',mobile?'m-assessment':'scope','Primary']]);
    detail('Phiên bản và nguồn',['Phiên bản 8 · văn bản đã cung cấp','Minh chứng riêng tư của chủ mục tiêu.']);
  } else if(section==='scope'||section==='pending'||section==='timeout'){
    const p=panel(a,left,section==='scope'?'Kiểm tra trước khi gửi':section==='pending'?'Đã nhận yêu cầu':'Lượt phân tích hết thời gian');
    badge(p.p,section==='scope'?'Đã chọn 1 đoạn':section==='pending'?'Đang chạy':'Timeout',section==='timeout');
    body(p,section==='scope'?proof:section==='pending'?'Bạn có thể rời màn hình và quay lại xem trạng thái.':'Minh chứng phiên bản 8 vẫn đã lưu. Bạn có thể thử lại hoặc lập bước tiếp theo thủ công.');
    actions(p,section==='scope'?[['Gửi phân tích','pending','Primary'],['Quay lại','evidence']]:section==='pending'?[['Xem kết quả mẫu','assessment','Primary'],['Thử nhánh timeout','timeout'],['Dừng lượt','evidence']]:[['Thử lại','scope','Primary'],['Lập bước thủ công','plan']]);
    detail('Phạm vi đã chọn',['Mục tiêu hiện tại · Minh chứng phiên bản 8','Tiêu chí SWE-TST-02']);
  } else if(section==='assessment'||section==='stale'){
    const p=panel(a,left,'Giải thích vì sao bài test phát hiện lỗi');
    badge(p.p,section==='stale'?'Nhận định cũ · phiên bản 8':'Hỗ trợ một phần',true);
    for(const [label,value] of [['R1 · Hành vi kỳ vọng','Gửi 0 và kỳ vọng bị từ chối.'],['R2 · Lỗi được phát hiện','Điều kiện biên dưới dùng < 0, làm assertion thất bại.'],['R3 · Giới hạn của assertion','Còn thiếu giải thích về biên trên hoặc đầu vào không nguyên.']]){
      txt(p.p,label,{size:15,bold:true,width:p.w});body(p,value);
    }
    const d=detail('Rà soát đối sánh',['Phiên bản 8 · SWE-TST-02','Đề xuất có căn cứ đang chờ bạn rà soát.']);
    badge(d.p,'Chưa rà soát');
    actions(d,[['Xác nhận và xem bước',go('plan'),'Primary'],['Xem lại minh chứng',go('evidence')]]);
  } else if(section==='plan'){
    const p=panel(a,left,'Chọn bước phát triển');badge(p.p,'Gợi ý có thể sửa');field(p,'Bước tiếp theo','Giải thích một giới hạn của assertion');field(p,'Đầu ra','2–3 câu về phạm vi mà test chưa kiểm tra');field(p,'Thời gian','15 phút');
    actions(p,[['Lưu bước tiếp theo',mobile?'m-today':'saved','Primary'],['Bỏ gợi ý',go('today')]]);
    detail('Vì sao chọn bước này',['Điều kiện R3 còn thiếu căn cứ.','Bạn có thể bổ sung một đoạn ngắn thay vì làm lại cả bài.']);
  } else if(section==='review'){
    const p=panel(a,left,'Ghi kết quả và điều chỉnh');field(p,'Kết quả đã làm','Đã bổ sung phần giới hạn ở biên trên');field(p,'Trở ngại','Hôm nay còn 15 phút');actions(p,[['Lưu và tiếp tục','today','Primary'],['Đổi bước tiếp theo','plan']]);
    const d=detail('Lịch rà soát',['Thứ Hai · 19:00 · Asia/Bangkok','Email đang tắt. Mốc rà soát hiển thị trong ứng dụng.']);badge(d.p,'Trong ứng dụng');
  } else if(section==='catalog'||section==='operator'){
    const p=panel(a,left,section==='operator'?'Rà soát bản nháp trước công bố':'Tiêu chí có nguồn');
    badge(p.p,section==='operator'?'Bản nháp cần rà soát':'SWE-TST-02');body(p,'Giải thích vì sao một bài test phát hiện một lỗi cụ thể.');
    if(section==='operator'){field(p,'Nguồn và lý do','Kiểm tra nguồn trước khi công bố');actions(p,[['Ghi rà soát',null,'Primary'],['Quay lại catalog','catalog']]);}
    else actions(p,[['Dùng trong mục tiêu','today','Primary'],['Xem luồng vận hành','operator']]);
    detail('Tiêu chí cá nhân',['Phạm vi riêng của chủ sở hữu','Điều kiện quan sát và nguồn được lưu theo phiên bản.']);
  } else if(section==='privacy'){
    const p=panel(a,left,'Xuất dữ liệu');body(p,'Tạo bản sao dữ liệu và lịch sử thuộc quyền truy cập của bạn.');actions(p,[['Yêu cầu xuất',null,'Primary'],['Quản lý tài khoản','access']]);
    const d=detail('Xóa dữ liệu',['Xem ảnh hưởng theo phạm vi và xác nhận trước khi chặn truy cập.']);badge(d.p,'Cần xác nhận',true);
  } else {
    const p=panel(a,left,'Đăng nhập hoặc khôi phục');field(p,'Email','ban@example.test');actions(p,[['Gửi yêu cầu khôi phục',null,'Primary'],['Quay về không gian','today']]);
    detail('Phản hồi khôi phục',['Nếu địa chỉ đủ điều kiện, hệ thống sẽ gửi hướng dẫn.']);
  }
}
const desktop=['today','evidence','scope','pending','assessment','timeout','plan','saved','review','stale','catalog','operator','privacy','access'];
for(const [i,id] of desktop.entries()) populate(id,shell(id,1280,id,760+(i%3)*1350,48+Math.floor(i/3)*960,false),false);
for(const [i,id] of ['today','evidence','assessment','plan'].entries())populate(id,shell('m-'+id,390,id,760+i*440,4950,true),true);
return {createdNodeIds:created,frames:Object.fromEntries(Object.entries(frames).map(([id,f])=>[id,{id:f.id,width:f.width,height:f.height}])),links:links.filter(([n,to])=>frames[to]&&frames[to].id!==n.parent?.id).map(([n,to])=>[n.id,frames[to].id]),font:'Inter'};
