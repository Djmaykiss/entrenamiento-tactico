import tkinter as tk
from tkinter import ttk
from tkinter import messagebox
import time
import winsound
import threading
import webbrowser
import webbrowser

BG="#0B1020"
FG="#F8FAFC"
GREEN="#34D399"
RED="#F87171"

class Timer:
    def __init__(self):
        self.root=tk.Tk()
        self.root.title("Entrenamiento Táctico")
        self.root.configure(bg=BG)
        self.root.geometry(f"{min(540,self.root.winfo_screenwidth()-32)}x{min(790,self.root.winfo_screenheight()-100)}")
        self.root.minsize(350, min(720,self.root.winfo_screenheight()-100))
        self.root.protocol("WM_DELETE_WINDOW",self.close)
        self.duration=300
        self.left=300
        self.deadline=0
        self.running=False
        self.active=False
        self.ended=False
        self.good=self.bad=self.expired=0
        self.elapsed=0
        self.segment=0
        self.warned=set()
        self.mode="normal"
        self.bubble_level=1
        self.sound=tk.BooleanVar(value=True)
        self.clock=tk.StringVar(value="05:00")
        self.score=tk.StringVar()
        self.good_var=tk.StringVar(value="0")
        self.bad_var=tk.StringVar(value="0")
        self.all_var=tk.StringVar(value="0")
        self.progress=tk.DoubleVar(value=100)
        self.session_start=None
        self.session_end=None
        self.total_clock=tk.StringVar(value="00:00:00")
        self.bubble_clock=tk.StringVar(value="Total 00:00:00")
        self.summary_score=tk.StringVar()
        self.summary_details=tk.StringVar()
        self.exercise=tk.StringVar()
        self.status=tk.StringVar(value="Listo para comenzar")
        self.start_label=tk.StringVar(value="Iniciar")
        self.minutes=tk.StringVar(value="5")
        self.seconds=tk.StringVar(value="0")
        self.color=GREEN
        self.build()
        self.paint()
        self.root.after(80,self.tick)
    def button(self,parent,label,fn,color="#121A2B",var=None):
        b=tk.Button(parent,text=label,textvariable=var,command=fn,bg=color,fg=FG,activebackground="#263246",activeforeground=FG,relief="flat",padx=10,pady=8,font=("Segoe UI",11),cursor="hand2")
        b.bind("<Enter>",lambda e:b.configure(bg="#263246") if str(b["state"])!="disabled" else None)
        b.bind("<Leave>",lambda e:b.configure(bg=color))
        return b
    def label(self,parent,text="",var=None,size=12,color=FG):
        return tk.Label(parent,text=text,textvariable=var,bg=BG,fg=color,font=("Segoe UI",size))
    def credits(self,parent,compact=False):
        frame=tk.Frame(parent,bg=BG)
        frame.pack(side="bottom",pady=4)
        for title,url in [("Michael Pérez" if compact else "Programador: Michael Pérez","https://djmaykiss.github.io/Minuevocurriculum/"),("Markingwebs" if compact else "© 2026 Todos los derechos reservados · Markingwebs","https://markingwebs.com/")]:
            link=tk.Label(frame,text=title,fg="#94A3B8",bg=BG,font=("Segoe UI",9 if compact else 10,"underline"),cursor="hand2")
            link.pack()
            link.bind("<Button-1>",lambda e,u=url:webbrowser.open(u))
    def credits(self,parent,bottom=True):
        frame=tk.Frame(parent,bg=BG)
        frame.pack(side="bottom" if bottom else "top",pady=4)
        for title,url in [("Programador: Michael Pérez","https://djmaykiss.github.io/Minuevocurriculum/"),("© 2026 Todos los derechos reservados · Markingwebs","https://markingwebs.com/")]:
            link=tk.Label(frame,text=title,bg=BG,fg="#94A3B8",font=("Segoe UI",9,"underline"),cursor="hand2")
            link.pack()
            link.bind("<Button-1>",lambda e,u=url:webbrowser.open(u))
    def cards(self,parent):
        row=tk.Frame(parent,bg=BG)
        row.pack(fill="x",pady=8)
        for title,var,color in [("BUENAS",self.good_var,GREEN),("MALAS",self.bad_var,RED),("TOTAL",self.all_var,FG)]:
            card=tk.Frame(row,bg="#121A2B",highlightbackground="#263246",highlightthickness=1)
            card.pack(side="left",fill="both",expand=True,padx=4)
            tk.Label(card,textvariable=var,bg="#121A2B",fg=color,font=("Segoe UI",23,"bold")).pack(pady=(5,0))
            tk.Label(card,text=title,bg="#121A2B",fg="#94A3B8",font=("Segoe UI",9)).pack(pady=(0,6))
    def build(self):
        style=ttk.Style(self.root)
        style.theme_use("clam")
        style.configure("Timer.Horizontal.TProgressbar",troughcolor="#263246",background=GREEN,bordercolor=BG,lightcolor=GREEN,darkcolor=GREEN,thickness=7)
        self.panel=tk.Frame(self.root,bg=BG)
        self.panel.pack(fill="both",expand=True,padx=18,pady=15)
        self.label(self.panel,"♞ Entrenamiento Táctico",size=22).pack(pady=(6,0))
        self.label(self.panel,"Cálculo · Táctica · Concentración",size=10,color="#94A3B8").pack(pady=(0,8))
        modes=tk.Frame(self.panel,bg=BG);modes.pack(pady=5)
        for label,mode in [("Normal","normal"),("Pantalla completa","full"),("Burbuja","float")]:
            self.button(modes,label,lambda m=mode:self.set_mode(m)).pack(side="left",padx=3)
        self.label(self.panel,"TIEMPO TOTAL DE ENTRENAMIENTO",size=10,color="#94A3B8").pack(pady=(6,0))
        self.label(self.panel,var=self.total_clock,size=26).pack()
        self.label(self.panel,var=self.exercise).pack(pady=5)
        self.big=self.label(self.panel,var=self.clock,size=54,color=GREEN);self.big.pack(pady=2)
        ttk.Progressbar(self.panel,variable=self.progress,maximum=100,style="Timer.Horizontal.TProgressbar").pack(fill="x",padx=16,pady=(0,8))
        settings=tk.Frame(self.panel,bg=BG);settings.pack(pady=8)
        self.label(settings,"Min").pack(side="left")
        tk.Entry(settings,textvariable=self.minutes,width=4,font=("Segoe UI",14),bg="#121A2B",fg=FG,insertbackground=FG,relief="flat").pack(side="left",padx=5)
        self.label(settings,"Seg").pack(side="left")
        tk.Entry(settings,textvariable=self.seconds,width=4,font=("Segoe UI",14),bg="#121A2B",fg=FG,insertbackground=FG,relief="flat").pack(side="left",padx=5)
        self.button(settings,"Aplicar tiempo",self.configure).pack(side="left",padx=5)
        controls=tk.Frame(self.panel,bg=BG);controls.pack(pady=7)
        self.button(controls,"",self.toggle,var=self.start_label).pack(side="left",padx=4)
        self.button(controls,"Reiniciar reloj",self.reset).pack(side="left",padx=4)
        results=tk.Frame(self.panel,bg=BG);results.pack(pady=7)
        self.ok=self.button(results,"✓ Resuelto",lambda:self.record(True),"#145344");self.ok.pack(side="left",padx=4)
        self.fail=self.button(results,"✗ No resuelto",lambda:self.record(False),"#642d3b");self.fail.pack(side="left",padx=4)
        self.cards(self.panel)
        self.label(self.panel,var=self.status,color="#94A3B8").pack(pady=5)
        tk.Checkbutton(self.panel,text="Avisos sonoros: 60, 30 y 10 segundos",variable=self.sound,bg=BG,fg=FG,selectcolor=BG,activebackground=BG,activeforeground=FG).pack()
        self.finish_btn=self.button(self.panel,"Terminar entrenamiento",self.finish);self.finish_btn.pack(fill="x",pady=6)
        self.credits(self.panel)
        self.bubble=tk.Frame(self.root,bg=BG,highlightbackground=GREEN,highlightthickness=2)
        drag=self.label(self.bubble,"⠿ Arrastrar · Entrenamiento",size=10,color="#94A3B8");drag.pack(fill="x")
        drag.bind("<ButtonPress-1>",self.drag_start);drag.bind("<B1-Motion>",self.drag_move)
        sizes=tk.Frame(self.bubble,bg=BG);sizes.pack(fill="x",pady=2)
        self.button(sizes,"−",lambda:self.resize_bubble(-1)).pack(side="left",padx=5)
        self.size_label=self.label(sizes,"Normal",size=10,color="#94A3B8");self.size_label.pack(side="left",expand=True)
        self.button(sizes,"+",lambda:self.resize_bubble(1)).pack(side="right",padx=5)
        self.small=self.label(self.bubble,var=self.clock,size=34,color=GREEN);self.small.pack(fill="both",expand=True)
        self.small.bind("<ButtonPress-1>",self.drag_start);self.small.bind("<B1-Motion>",self.drag_move)
        self.label(self.bubble,var=self.bubble_clock,size=11,color="#94A3B8").pack()
        ttk.Progressbar(self.bubble,variable=self.progress,maximum=100,style="Timer.Horizontal.TProgressbar").pack(fill="x",padx=10,pady=4)
        bar=tk.Frame(self.bubble,bg=BG);bar.pack(pady=3)
        self.bok=self.button(bar,"✓",lambda:self.record(True),"#145344");self.bok.pack(side="left",padx=2)
        self.button(bar,"▶/Ⅱ",self.toggle).pack(side="left",padx=2)
        self.bfail=self.button(bar,"✗",lambda:self.record(False),"#642d3b");self.bfail.pack(side="left",padx=2)
        self.button(bar,"↗",lambda:self.set_mode("normal")).pack(side="left",padx=2)
        self.button(self.bubble,"Terminar",self.finish).pack(pady=(0,2))
        self.credits(self.bubble,True)
        self.summary=tk.Frame(self.root,bg=BG)
        self.label(self.summary,"♞ Entrenamiento finalizado",size=22).pack(pady=24)
        self.label(self.summary,"TIEMPO TOTAL DE ENTRENAMIENTO",size=11,color="#94A3B8").pack()
        self.label(self.summary,var=self.total_clock,size=46,color=GREEN).pack(pady=10)
        self.cards(self.summary)
        self.label(self.summary,var=self.summary_details,size=13,color="#94A3B8").pack(pady=12)
        self.button(self.summary,"Nuevo entrenamiento",self.new_session,"#145344").pack(pady=20)
        self.button(self.summary,"Cerrar",self.close).pack()
        self.credits(self.summary)
        self.root.bind("<Escape>",lambda e:self.set_mode("normal"))
    def set_mode(self,mode):
        if self.ended:return
        if self.mode=="normal":self.normal_geometry=self.root.geometry()
        self.root.attributes("-fullscreen",False)
        self.root.attributes("-topmost",False)
        self.root.overrideredirect(False)
        self.mode=mode
        self.panel.pack_forget();self.bubble.pack_forget()
        if mode=="float":
            self.root.minsize(200,110)
            self.root.overrideredirect(True)
            self.root.attributes("-topmost",True)
            self.bubble.pack(fill="both",expand=True)
            self.root.geometry("+100+100")
            self.resize_bubble(0)
        else:
            self.root.minsize(350, min(720,self.root.winfo_screenheight()-100))
            self.root.geometry(getattr(self,"normal_geometry","540x790"))
            self.panel.pack(fill="both",expand=True,padx=18,pady=15)
            if mode=="full":self.root.attributes("-fullscreen",True)
    def resize_bubble(self,delta):
        self.bubble_level=max(0,min(3,self.bubble_level+delta))
        w,h,f,name=[(250,300,30,"Pequeña"),(280,320,38,"Normal"),(350,365,52,"Grande"),(440,420,68,"Muy grande")][self.bubble_level]
        self.small.configure(font=("Segoe UI",f,"bold"))
        self.size_label.configure(text=name)
        self.root.update_idletasks()
        w=min(max(w,self.bubble.winfo_reqwidth()),self.root.winfo_screenwidth())
        h=min(max(h,self.bubble.winfo_reqheight()),self.root.winfo_screenheight()-50)
        x=max(0,min(self.root.winfo_x(),self.root.winfo_screenwidth()-w))
        y=max(0,min(self.root.winfo_y(),self.root.winfo_screenheight()-h))
        self.root.geometry(f"{w}x{h}+{x}+{y}")
    def drag_start(self,e):
        self.dx=e.x_root-self.root.winfo_x();self.dy=e.y_root-self.root.winfo_y()
    def drag_move(self,e):
        self.root.geometry("+%d+%d"%(e.x_root-self.dx,e.y_root-self.dy))
    def beep(self,alarm=False):
        if not self.sound.get():return
        def play():
            try:
                for f,d in ([(950,220),(650,220)]*3 if alarm else [(880,170)]):winsound.Beep(f,d)
            except RuntimeError:pass
        threading.Thread(target=play,daemon=True).start()
    @staticmethod
    def format_time(value):
        n=max(0,int(value))
        return f"{n//3600:02d}:{(n//60)%60:02d}:{n%60:02d}"
    def paint_session(self):
        total=0 if self.session_start is None else (self.session_end if self.session_end is not None else time.monotonic())-self.session_start
        value=self.format_time(total)
        self.total_clock.set(value)
        self.bubble_clock.set("Total "+value)
    def paint(self):
        self.paint_session()
        s=max(0,int(self.left+0.999))
        self.clock.set(f"{s//60:02d}:{s%60:02d}")
        self.score.set(f"{self.good} buenas · {self.bad} malas · {self.good+self.bad} total")
        self.good_var.set(str(self.good));self.bad_var.set(str(self.bad));self.all_var.set(str(self.good+self.bad))
        self.progress.set(max(0,min(100,self.left/self.duration*100)))
        self.exercise.set(f"Ejercicio #{self.good+self.bad+1}")
        self.start_label.set("Pausar" if self.running else "Continuar" if self.active else "Iniciar")
        color=RED if s<=10 else "#fbbf24" if s<=60 else GREEN
        self.big.configure(fg=color);self.small.configure(fg=color)
        ttk.Style(self.root).configure("Timer.Horizontal.TProgressbar",background=color,lightcolor=color,darkcolor=color)
        for b in [self.ok,self.fail,self.bok,self.bfail]:b.configure(state="normal" if self.active and not self.ended else "disabled")
    def stop(self):
        if self.running:self.elapsed+=max(0,min(time.monotonic(),self.deadline)-self.segment)
        self.running=False
    def reset(self):
        self.stop();self.left=self.duration;self.active=False;self.warned=set();self.paint()
    def begin(self):
        if self.ended or self.running:return
        if self.session_start is None:self.session_start=time.monotonic()
        self.segment=time.monotonic();self.deadline=self.segment+self.left;self.active=self.running=True;self.status.set("Calculando...");self.paint()
    def toggle(self):
        if self.running:
            if self.refresh():return
            self.stop();self.status.set("En pausa");self.paint()
        else:
            if not self.sync_duration():return
            self.begin()
    def sync_duration(self):
        try:
            m=int(self.minutes.get());s=int(self.seconds.get())
            if not 0<=m<=180 or not 0<=s<=59 or m*60+s<=0:raise ValueError()
        except ValueError:
            self.status.set("Introduce un tiempo válido");return False
        if m*60+s!=self.duration:self.duration=m*60+s;self.reset()
        return True
    def configure(self):
        try:
            m=int(self.minutes.get());s=int(self.seconds.get())
            if not 0<=m<=180 or not 0<=s<=59 or m*60+s<=0:raise ValueError()
        except ValueError:
            messagebox.showerror("Tiempo","Introduce un tiempo válido.");return
        self.duration=m*60+s;self.reset();self.status.set("Tiempo configurado")
    def refresh(self):
        if not self.running:return False
        old=self.left;self.left=max(0,self.deadline-time.monotonic())
        if self.left<=0:
            self.stop();self.bad+=1;self.expired+=1;self.beep(True)
            self.status.set("Tiempo agotado: no resuelto")
            self.reset();self.begin();self.status.set("Tiempo agotado: no resuelto");return True
        for n in (60,30,10):
            if old>n>=self.left and n not in self.warned:
                self.warned.add(n);self.beep();self.status.set(f"Quedan {n} segundos")
        self.paint();return False
    def tick(self):
        self.refresh();self.paint_session();self.root.after(80,self.tick)
    def record(self,ok):
        if not self.active or self.ended:return
        if self.refresh():return
        self.stop()
        if ok:self.good+=1
        else:self.bad+=1
        self.status.set("Ejercicio resuelto" if ok else "Ejercicio no resuelto")
        self.reset();self.begin();self.status.set("Ejercicio resuelto" if ok else "Ejercicio no resuelto")
    def finish(self):
        if self.ended:return
        self.refresh()
        self.stop()
        self.session_end=time.monotonic()
        self.active=False
        if self.mode=="float":self.set_mode("normal")
        self.ended=True
        self.paint()
        total=self.good+self.bad
        accuracy=round(100*self.good/total) if total else 0
        self.summary_score.set(f"Buenas: {self.good}   |   Malas: {self.bad}")
        self.summary_details.set(f"Ejercicios realizados: {total}\nEfectividad: {accuracy}%\nTiempos agotados: {self.expired}\nTiempo activo: {self.format_time(self.elapsed)}")
        self.panel.pack_forget()
        self.bubble.pack_forget()
        self.summary.pack(fill="both",expand=True,padx=18,pady=15)
    def new_session(self):
        self.good=self.bad=self.expired=0
        self.elapsed=0
        self.session_start=self.session_end=None
        self.ended=False
        self.summary.pack_forget()
        self.set_mode("normal")
        self.status.set("Nuevo entrenamiento")
        self.reset()
    def close(self):
        self.stop();self.root.destroy()

if __name__=="__main__":
    Timer().root.mainloop()
