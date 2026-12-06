from pathlib import Path
from xml.sax.saxutils import escape
from reportlab.pdfgen import canvas
from reportlab.lib.colors import HexColor, white
from reportlab.lib.styles import ParagraphStyle
from reportlab.platypus import Paragraph
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from PIL import Image, ImageOps, ImageDraw
import pypdfium2

docs=Path("docs")
for name,file in [("UI","segoeui.ttf"),("Bold","segoeuib.ttf"),("Mono","consola.ttf")]:
    pdfmetrics.registerFont(TTFont(name, str(Path("C:/Windows/Fonts")/file)))
green=HexColor("#136045")
ink=HexColor("#172920")
muted=HexColor("#486257")
mint=HexColor("#edf6f0")
W,H=595.28,841.89
margin=57
width=W-2*margin
source=(docs/"Rapport_FootRent.md").read_text(encoding="utf8").split("<!-- page -->")
c=canvas.Canvas(str(docs/"Rapport_FootRent.pdf"),pagesize=(W,H))
c.setTitle("FootRent - Rapport de mini-projet SOA")
c.setSubject("Architecture SOA et services web - LSI3 2026-2027")

def txt(text,x,y,size=11,font="UI",color=ink):
    c.setFont(font,size)
    c.setFillColor(color)
    c.drawString(x,y,text)

def para(text,y,size=11,font="UI",color=ink,x=margin,w=width,lead=None):
    st=ParagraphStyle("p",fontName=font,fontSize=size,leading=lead or size*1.4,textColor=color)
    p=Paragraph(escape(text).replace("\n","<br/>"),st)
    _,h=p.wrap(w,H)
    p.drawOn(c,x,y-h)
    return y-h

def box(x,top,w,h,title,detail):
    c.setFillColor(mint)
    c.roundRect(x,top-h,w,h,7,stroke=0,fill=1)
    txt(title,x+10,top-19,10,"Bold",green)
    para(detail,top-24,8.4,x=x+10,w=w-20)

def arrow(x,y,x2,y2):
    c.setStrokeColor(green)
    c.setLineWidth(1)
    c.line(x,y,x2,y2)
    from math import atan2, cos, sin
    a=atan2(y2-y,x2-x)
    for b in (a-.48,a+.48):
        c.line(x2,y2,x2-7*cos(b),y2-7*sin(b))

def arch(y):
    x=margin
    box(x,y-35,109,60,"Client JavaFX","Tableaux, formulaires et catalogue XML")
    box(x+165,y,125,42,"SOAP · Metro","Devis et disponibilité")
    box(x+165,y-51,125,42,"REST · Jersey","CRUD en JSON")
    box(x+345,y-35,137,60,"Couche commune","FootRentService et JDBC")
    arrow(x+109,y-48,x+165,y-22)
    arrow(x+109,y-82,x+165,y-73)
    arrow(x+290,y-22,x+345,y-48)
    arrow(x+290,y-73,x+345,y-82)
    box(x+345,y-115,137,40,"SQLite","data/footrent.db")
    arrow(x+412,y-95,x+412,y-115)
    txt("HTTP",x+122,y-61,8,"Bold",green)
    return y-169

def classes(y):
    x=margin
    box(x,y,138,43,"FootRentService","Règles et transactions")
    box(x+178,y,126,43,"FootRentDao","Requêtes SQL")
    box(x+342,y,140,43,"Base","Connexions SQLite")
    arrow(x+138,y-20,x+178,y-20)
    arrow(x+138,y-31,x+342,y-48)
    box(x+47,y-66,139,40,"Terrain","id, type, prixHoraire, actif")
    box(x+291,y-66,153,40,"Reservation","terrainId, date, durée, total")
    c.line(x+186,y-87,x+291,y-87)
    txt("1",x+193,y-81,9,"UI",green)
    txt("0..*",x+267,y-81,9,"UI",green)
    return y-123

def routes(y):
    rows=[("Méthode","URI relative","Résultat"),("GET","/{ressource}","200 · liste"),("GET","/{ressource}/{id}","200 · élément"),("POST","/{ressource}","201 · création et Location"),("PUT","/{ressource}/{id}","200 · modification"),("DELETE","/{ressource}/{id}","204 · suppression")]
    for i,row in enumerate(rows):
        c.setFillColor(green if i==0 else mint if i%2 else HexColor("#f7faf8"))
        c.rect(margin,y-23,width,23,stroke=0,fill=1)
        for x,cell in zip((margin+10,margin+120,margin+292),row):
            txt(cell,x,y-15,10,"Bold" if i==0 else "UI",white if i==0 else ink)
        y-=23
    return y-13

def header(page):
    txt("FOOTRENT  /  MINI-PROJET SOA",margin,H-39,9,"Bold",green)
    c.setStrokeColor(HexColor("#bcd9cb"))
    c.line(margin,H-48,W-margin,H-48)
    c.line(margin,45,W-margin,45)
    txt("Faculté des Sciences de Sfax  ·  LSI3  ·  2026-2027",margin,28,8.5,"UI",muted)
    txt(f"{page:02d} / {len(source):02d}",W-margin-34,28,8.5,"Bold",green)

c.setFillColor(HexColor("#0f3326"))
c.rect(0,0,W,H,stroke=0,fill=1)
cream=HexColor("#d4eee1")
txt("UNIVERSITÉ DE SFAX",margin,H-84,13,"Bold",cream)
txt("Faculté des Sciences de Sfax",margin,H-108,15,"Bold",white)
txt("Département d’Informatique et des Communications",margin,H-129,11,"UI",cream)
txt("FOOTRENT",margin,558,58,"Bold",white)
c.setStrokeColor(HexColor("#6cdca4"))
c.setLineWidth(2)
c.line(margin,534,margin+71,534)
para("Conception et réalisation d’une application orientée services de gestion et réservation de terrains de football",
    505,22,"Bold",white,lead=29)
txt("Architecture SOA et services web",margin,355,14,"UI",cream)
txt("LSI3   ·   Année universitaire 2026-2027",margin,332,13,"UI",cream)
txt("Enseignants responsables",margin,241,12,"Bold",white)
txt("Corinne Amel ZAYANI  ·  Hela HAKIM  ·  Nader BENHMED",margin,219,11,"UI",cream)
txt(next(line for line in source[0].splitlines() if line.startswith("Étudiant")),margin,133,12,"UI",white)
txt(next(line for line in source[0].splitlines() if line.startswith("Groupe")),margin,104,12,"UI",white)
c.showPage()

for i,part in enumerate(source[1:],2):
    header(i)
    premier,*blocs=part.strip().split("\n\n")
    y=para(premier.removeprefix("## "),H-71,25,"Bold",green,lead=30)-20
    for bloc in blocs:
        if bloc.startswith("### "):
            y=para(bloc[4:],y,13,"Bold",green)-8
        elif bloc=="@architecture":
            y=arch(y)
        elif bloc=="@classes":
            y=classes(y)
        elif bloc=="@rest":
            y=routes(y)
        elif bloc.startswith("@image "):
            nom,legende=bloc[7:].split(" | ",1)
            image_width=width-45
            with Image.open(docs/nom) as capture:
                h=image_width*capture.height/capture.width
            c.drawImage(str(docs/nom),margin,y-h,image_width,h)
            y=para(legende,y-h-5,8.5,"UI",muted)-13
        elif bloc.startswith("@code "):
            import re
            from PIL import ImageFont
            from reportlab.lib.utils import ImageReader

            reference, legende = bloc[6:].split(" | ", 1)
            chemin, plage = reference.rsplit(":", 1)
            debut, fin = map(int, plage.split("-"))
            lignes = Path(chemin).read_text(encoding="utf8").splitlines()[debut-1:fin]
            assert len(lignes) == fin - debut + 1, reference
            # Capture d'extrait à partir du fichier source, avec numéros réels.
            fonte = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 17)
            normal = "#e6edf3"
            blocs_code = Image.new("RGB", (1240, 65 + 29 * len(lignes)), "#111c26")
            dessin = ImageDraw.Draw(blocs_code)
            dessin.rectangle((0, 0, blocs_code.width, 42), fill="#203745")
            dessin.text((22, 10), f"{Path(chemin).name}  ·  lignes {plage}", font=fonte, fill="#bdebd9")
            motif = r'//.*|"[^"]*"|@[A-Za-z]+|\b(?:public|private|return|new|try|catch|throw|throws|if|for|var|int|long|static|void|boolean)\b'
            for index, ligne in enumerate(lignes, debut):
                ligne = ligne.expandtabs(4)
                position = 56 + 29 * (index - debut)
                dessin.text((20, position), str(index), font=fonte, fill="#9aafbf")
                dessin.text((72, position), ligne, font=fonte, fill=normal)
                assert fonte.getlength(ligne) + 72 < blocs_code.width, (reference, index)
                for jeton in re.finditer(motif, ligne):
                    valeur = jeton.group()
                    couleur = "#8da797" if valeur.startswith("//") else "#a7e3bb" if valeur.startswith('"') else "#deb4ff"
                    dessin.text((72 + fonte.getlength(ligne[:jeton.start()]), position),
                                valeur, font=fonte, fill=couleur)
            h = width * blocs_code.height / blocs_code.width
            c.drawImage(ImageReader(blocs_code), margin, y-h, width, h)
            y=para(legende,y-h-6,9,"UI",muted)-17

        elif bloc.startswith("> "):
            lignes=bloc.splitlines()
            h=len(lignes)*13+17
            c.setFillColor(mint)
            c.roundRect(margin,y-h,width,h,5,stroke=0,fill=1)
            for j,ligne in enumerate(lignes):
                txt(ligne[2:],margin+10,y-16-j*13,9.4,"Mono",ink)
            y-=h+13
        else:
            y=para(bloc,y,10.8,lead=15)-11
    assert y>52,(i,y)
    c.showPage()
c.save()

Path("tmp").mkdir(exist_ok=True)
pdf=pypdfium2.PdfDocument(str(docs/"Rapport_FootRent.pdf"))
montage=Image.new("RGB",(1200,510*((len(pdf)+4)//5)),"#dce7df")
for i,page in enumerate(pdf):
    im=page.render(scale=1.25).to_pil().convert("RGB")
    im.save(f"tmp/rapport-{i+1:02d}.png")
    im.thumbnail((229,475))
    montage.paste(im,((i%5)*240+5,(i//5)*510+4))
montage.save("tmp/rapport-montage.png")
print(len(pdf),"pages rendues")