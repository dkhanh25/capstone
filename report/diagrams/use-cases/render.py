"""Render RP07 UML use-case images from a shared manifest; Pillow only, no TeX.

Run from any working directory: python report/diagrams/use-cases/render.py
Fonts are an explicit optional argument for cross-platform reproduction.
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import argparse,json,html

HERE=Path(__file__).resolve().parent
OUT=HERE.parents[1]/'images'/'use-cases'
FONT_CANDIDATES=['C:/Windows/Fonts/arial.ttf','/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf','/Library/Fonts/Arial.ttf']

def main():
    parser=argparse.ArgumentParser();parser.add_argument('--font');args=parser.parse_args()
    font_path=args.font or next((p for p in FONT_CANDIDATES if Path(p).exists()),None)
    if not font_path:raise SystemExit('Supply --font with a Unicode TrueType font.')
    manifest=json.loads((HERE/'manifest.json').read_text(encoding='utf-8'))
    OUT.mkdir(parents=True,exist_ok=True)
    for group in manifest['views']:
        cases=[manifest['cases'][k] for k in group['cases']]
        width=1400;height=140*len(cases)+160;scale=2
        im=Image.new('RGB',(width*scale,height*scale),'white');d=ImageDraw.Draw(im)
        svg=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}" role="img" aria-labelledby="title desc">',f'<title id="title">{html.escape(group["id"]+": "+group["title"])}</title>','<desc id="desc">Black and white UML use-case diagram. Actors outside one system boundary; solid associations show participation, not execution order. UC08b is excluded.</desc>','<rect width="100%" height="100%" fill="white"/>']
        def line(a,b,w=2):
            d.line(tuple(round(v*scale) for v in (*a,*b)),fill='black',width=w*scale)
            svg.append(f'<line x1="{a[0]}" y1="{a[1]}" x2="{b[0]}" y2="{b[1]}" stroke="black" stroke-width="{w}"/>')
        def rect(box):
            d.rectangle(tuple(round(v*scale) for v in box),outline='black',width=2*scale)
            svg.append(f'<rect x="{box[0]}" y="{box[1]}" width="{box[2]-box[0]}" height="{box[3]-box[1]}" fill="none" stroke="black" stroke-width="2"/>')
        def ellipse(box,fill=True):
            d.ellipse(tuple(round(v*scale) for v in box),fill='white' if fill else None,outline='black',width=2*scale)
            svg.append(f'<ellipse cx="{(box[0]+box[2])/2}" cy="{(box[1]+box[3])/2}" rx="{(box[2]-box[0])/2}" ry="{(box[3]-box[1])/2}" fill="white" stroke="black" stroke-width="2"/>')
        def text(t,x,y,size=28,max_width=650):
            font=ImageFont.truetype(font_path,size*scale);words=t.split();rows=[];current=''
            for word in words:
                candidate=(current+' '+word).strip()
                if current and d.textlength(candidate,font=font)>max_width*scale:rows.append(current);current=word
                else:current=candidate
            if current:rows.append(current)
            row_h=size*1.3
            for i,row in enumerate(rows):
                yy=y+(i-(len(rows)-1)/2)*row_h
                d.text((x*scale,yy*scale),row,font=font,fill='black',anchor='mm')
                svg.append(f'<text x="{x}" y="{yy}" text-anchor="middle" dominant-baseline="central" font-family="Arial,DejaVu Sans,sans-serif" font-size="{size}">{html.escape(row)}</text>')
            return len(rows)
        positions={case['id']:170+i*140 for i,case in enumerate(cases)}
        actor_cases={a:[c['id'] for c in cases if a in c['actors']] for a in manifest['actors']}
        actor_pos={}
        for actor,ids in actor_cases.items():
            if not ids:continue
            y=sum(positions[id] for id in ids)/len(ids);x=120 if actor=='A01' else 1240
            if actor=='A02' and actor_cases.get('A04'):y-=35
            actor_pos[actor]=(x,y)
            # Shared straight approach keeps association fans away from actor labels.
            hand=(x+30 if actor=='A01' else x-30,y)
            approach=(275 if actor=='A01' else 1105,y)
            line(hand,approach)
            for id in ids:line(approach,(340 if actor=='A01' else 1050,positions[id]))
        rect((300,60,1090,height-65));text('Nền tảng phát triển kỹ năng SWE',695,90,27,740)
        for case in cases:
            y=positions[case['id']];ellipse((340,y-50,1050,y+50))
            rows=text(case['id']+' — '+case['vi'],695,y,25,500)
            if rows>2:raise ValueError('Use-case label exceeds two rows: '+case['id'])
        for id,(x,y) in actor_pos.items():
            ellipse((x-14,y-48,x+14,y-20));line((x,y-20),(x,y+22));line((x-30,y),(x+30,y));line((x,y+22),(x-25,y+49));line((x,y+22),(x+25,y+49))
            text(id+' — '+manifest['actors'][id],x,y+83,24,240)
        svg.append('</svg>')
        target=OUT/group['file'];im.save(target.with_suffix('.png'),dpi=(300,300))
        target.with_suffix('.svg').write_text('\n'.join(svg)+'\n',encoding='utf-8')
        print(group['id']+': '+str(target.with_suffix('.png').relative_to(HERE.parents[2]))+' + SVG')

if __name__=='__main__':main()
