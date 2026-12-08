import tkinter as tk
from tkinter import ttk
from tkinter import messagebox
import time
import winsound
import threading
import webbrowser

BG="#0B1020"
FG="#F8FAFC"
GREEN="#34D399"
RED="#F87171"

class Timer:
    def __init__(self):
        self.root=tk.Tk()
        self.root.title("Entrenamiento Táctico Streaming - Control")
        self.root.configure(bg=BG)
        self.root.geometry(f"{min(560,self.root.winfo_screenwidth()-32)}x{min(660,self.root.winfo_screenheight()-100)}")
        self.root.minsize(390, min(460,self.root.winfo_screenheight()-100))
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
        self.stream_window=None
        self.stream_clock=None
        self.bubble_width=290
        self.bubble_height=300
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
        b=tk.Button(parent,text=label,textvariable=var,command=fn,bg=color,fg=FG,activebackground="#263246",activeforeground=FG,relief="flat",padx=9,pady=5,font=("Segoe UI",10),cursor="hand2")
        b.bind("<Enter>",lambda e:b.configure(bg="#263246") if str(b["state"])!="disabled" else None)
        b.bind("<Leave>",lambda e:b.configure(bg=color))
        return b
    def label(self,parent,text="",var=None,size=12,color=FG):
        return tk.Label(parent,text=text,textvariable=var,bg=BG,fg=color,font=("Segoe UI",size))
    def credits(self,parent,bottom=True,compact=False):
        frame=tk.Frame(parent,bg=BG)
        frame.pack(side="bottom" if bottom else "top",pady=4)
        for title,url in [("Michael Pérez" if compact else "Programador: Michael Pérez","https://djmaykiss.github.io/Minuevocurriculum/"),("Markingwebs" if compact else "© 2026 Todos los derechos reservados · Markingwebs","https://markingwebs.com/")]:
            link=tk.Label(frame,text=title,bg=BG,fg="#94A3B8",font=("Segoe UI",8 if compact else 9,"underline"),cursor="hand2")
            link.pack(side="left",padx=4) if compact else link.pack()
            link.bind("<Button-1>",lambda e,u=url:webbrowser.open(u))
    def cards(self,parent):
        row=tk.Frame(parent,bg=BG)
        row.pack(fill="x",pady=4)
        for title,var,color in [("BUENAS",self.good_var,GREEN),("MALAS",self.bad_var,RED),("TOTAL",self.all_var,FG)]:
            card=tk.Frame(row,bg="#121A2B",highlightbackground="#263246",highlightthickness=1)
            card.pack(side="left",fill="both",expand=True,padx=4)
            tk.Label(card,textvariable=var,bg="#121A2B",fg=color,font=("Segoe UI",19,"bold")).pack(pady=(3,0))
            tk.Label(card,text=title,bg="#121A2B",fg="#94A3B8",font=("Segoe UI",9)).pack(pady=(0,3))
    def build(self):
        style=ttk.Style(self.root)
        style.theme_use("clam")
        style.configure("Timer.Horizontal.TProgressbar",troughcolor="#263246",background=GREEN,bordercolor=BG,lightcolor=GREEN,darkcolor=GREEN,thickness=7)
        self.panel=tk.Frame(self.root,bg=BG)
        self.panel.pack(fill="both",expand=True,padx=18,pady=10)
        # Fixed footer, independent of scrolling content.
        footer=tk.Frame(self.panel,bg=BG)
        footer.pack(side="bottom",fill="x")
        self.finish_btn=self.button(footer,"Terminar entrenamiento",self.finish,"#145344")
        self.finish_btn.pack(fill="x",pady=(5,2))
        self.credits(footer,compact=True)
        # Scrollable body prevents controls from disappearing on smaller screens.
        viewport=tk.Frame(self.panel,bg=BG)
        viewport.pack(fill="both",expand=True)
        canvas=tk.Canvas(viewport,bg=BG,highlightthickness=0,borderwidth=0)
        scroll=ttk.Scrollbar(viewport,orient="vertical",command=canvas.yview)
        scroll.pack(side="right",fill="y")
        canvas.pack(side="left",fill="both",expand=True)
        canvas.configure(yscrollcommand=scroll.set)
        body=tk.Frame(canvas,bg=BG)
        win=canvas.create_window(0,0,anchor="nw",window=body)
        body.bind("<Configure>",lambda e:canvas.configure(scrollregion=canvas.bbox("all")))
        canvas.bind("<Configure>",lambda e:canvas.itemconfigure(win,width=e.width))
        def wheel(e):
            if self.mode!="float" and not self.ended and self.panel.winfo_ismapped():
                canvas.yview_scroll(-int(e.delta/120),"units")
        self.root.bind("<MouseWheel>",wheel,add="+")
        self.label(body,"♞ Entrenamiento Táctico Streaming",size=19).pack(pady=(1,0))
        self.label(body,"Cálculo · Táctica · Concentración",size=9,color="#94A3B8").pack()
        modes=tk.Frame(body,bg=BG);modes.pack(fill="x",pady=5)
        for label,mode in [("Normal","normal"),("Pantalla completa","full"),("Burbuja","float")]:
            self.button(modes,label,lambda m=mode:self.set_mode(m)).pack(side="left",fill="x",expand=True,padx=2)
        self.button(body,"Modo Streaming · OBS / TikTok",self.open_stream,"#263246").pack(fill="x",pady=(0,4))
        session=tk.Frame(body,bg="#121A2B",highlightbackground="#263246",highlightthickness=1)
        session.pack(fill="x",pady=3)
        tk.Label(session,text="TIEMPO TOTAL DE ENTRENAMIENTO",font=("Segoe UI",9),bg="#121A2B",fg="#94A3B8").pack(pady=(3,0))
        tk.Label(session,textvariable=self.total_clock,font=("Segoe UI",21,"bold"),bg="#121A2B",fg=FG).pack(pady=(0,3))
        timer=tk.Frame(body,bg="#121A2B",highlightbackground="#263246",highlightthickness=1)
        timer.pack(fill="x",pady=3)
        tk.Label(timer,textvariable=self.exercise,font=("Segoe UI",10),bg="#121A2B",fg="#94A3B8").pack(pady=(4,0))
        self.big=tk.Label(timer,textvariable=self.clock,font=("Segoe UI",44,"bold"),bg="#121A2B",fg=GREEN)
        self.big.pack()
        ttk.Progressbar(timer,variable=self.progress,maximum=100,style="Timer.Horizontal.TProgressbar").pack(fill="x",padx=12,pady=(0,8))
        settings=tk.Frame(body,bg=BG);settings.pack(pady=5)
        self.label(settings,"Min",size=10).pack(side="left")
        tk.Entry(settings,textvariable=self.minutes,width=4,font=("Segoe UI",12),bg="#121A2B",fg=FG,insertbackground=FG,relief="flat").pack(side="left",padx=4)
        self.label(settings,"Seg",size=10).pack(side="left")
        tk.Entry(settings,textvariable=self.seconds,width=4,font=("Segoe UI",12),bg="#121A2B",fg=FG,insertbackground=FG,relief="flat").pack(side="left",padx=4)
        self.button(settings,"Aplicar tiempo",self.configure).pack(side="left",padx=4)
        controls=tk.Frame(body,bg=BG);controls.pack(fill="x",pady=3)
        self.button(controls,"",self.toggle,"#145344",var=self.start_label).pack(side="left",fill="x",expand=True,padx=2)
        self.button(controls,"Reiniciar reloj",self.reset).pack(side="left",fill="x",expand=True,padx=2)
        results=tk.Frame(body,bg=BG);results.pack(fill="x",pady=3)
        self.ok=self.button(results,"✓ Resuelto",lambda:self.record(True),"#145344");self.ok.pack(side="left",fill="x",expand=True,padx=2)
        self.fail=self.button(results,"✗ No resuelto",lambda:self.record(False),"#642d3b");self.fail.pack(side="left",fill="x",expand=True,padx=2)
        self.cards(body)
        self.label(body,var=self.status,size=10,color="#94A3B8").pack(pady=2)
        tk.Checkbutton(body,text="Avisos sonoros: 60, 30 y 10 segundos",variable=self.sound,bg=BG,fg=FG,selectcolor=BG,activebackground=BG,activeforeground=FG,font=("Segoe UI",9)).pack(pady=2)
        self.bubble=tk.Frame(self.root,bg=BG,highlightbackground=GREEN,highlightthickness=2)
        drag=self.label(self.bubble,"⠿ Arrastrar · Ajustar en esquina",size=10,color="#94A3B8");drag.pack(fill="x")
        drag.bind("<ButtonPress-1>",self.drag_start);drag.bind("<B1-Motion>",self.drag_move)
        self.small=self.label(self.bubble,var=self.clock,size=34,color=GREEN);self.small.pack(fill="both",expand=True)
        self.small.bind("<ButtonPress-1>",self.drag_start);self.small.bind("<B1-Motion>",self.drag_move)
        self.label(self.bubble,var=self.bubble_clock,size=11,color="#94A3B8").pack()
        ttk.Progressbar(self.bubble,variable=self.progress,maximum=100,style="Timer.Horizontal.TProgressbar").pack(fill="x",padx=10,pady=4)
        bar=tk.Frame(self.bubble,bg=BG);bar.pack(pady=3)
        self.bok=self.button(bar,"✓",lambda:self.record(True),"#145344");self.bok.pack(side="left",padx=2)
        self.button(bar,"▶/Ⅱ",self.toggle).pack(side="left",padx=2)
        self.bfail=self.button(bar,"✗",lambda:self.record(False),"#642d3b");self.bfail.pack(side="left",padx=2)
        self.button(bar,"↗",lambda:self.set_mode("normal")).pack(side="left",padx=2)
        self.button(self.bubble,"Streaming",self.open_stream).pack(pady=(0,2))
        self.button(self.bubble,"Terminar",self.finish).pack(pady=(0,2))
        self.credits(self.bubble,compact=True)
        grip=tk.Label(self.bubble,text="◢",bg=BG,fg=GREEN,cursor="size_nw_se",font=("Segoe UI",13))
        grip.place(relx=1,rely=1,anchor="se")
        grip.bind("<ButtonPress-1>",self.resize_start)
        grip.bind("<B1-Motion>",self.resize_drag)
        self.bubble.bind("<Configure>",self.scale_bubble)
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
        self.root.bind("<Control-Return>",lambda e:self.finish())
    def open_stream(self):
        if self.stream_window is not None and self.stream_window.winfo_exists():
            self.stream_window.deiconify()
            self.stream_window.lift()
            return
        win=tk.Toplevel(self.root)
        self.stream_window=win
        win.title("Entrenamiento Táctico - Reloj Streaming")
        win.configure(bg=BG)
        win.geometry("360x170")
        win.minsize(180,90)
        win.resizable(True,True)
        win.protocol("WM_DELETE_WINDOW",self.close_stream)
        self.stream_clock=tk.Label(win,textvariable=self.clock,bg=BG,fg=GREEN,font=("Segoe UI",54,"bold"))
        self.stream_clock.pack(fill="both",expand=True)
        tk.Label(win,textvariable=self.exercise,bg=BG,fg="#94A3B8",font=("Segoe UI",10)).pack()
        ttk.Progressbar(win,variable=self.progress,maximum=100,style="Timer.Horizontal.TProgressbar").pack(fill="x",padx=8,pady=5)
        def resize(e):
            if e.widget==win:
                self.stream_clock.configure(font=("Segoe UI",max(18,min(150,int(min(e.width*.15,(e.height-40)*.55)))),"bold"))
        win.bind("<Configure>",resize)
        self.paint()
    def close_stream(self):
        if self.stream_window is not None:
            self.stream_window.destroy()
        self.stream_window=None
        self.stream_clock=None
    def set_mode(self,mode):
        if self.ended:return
        if self.mode=="normal":self.normal_geometry=self.root.geometry()
        self.root.attributes("-fullscreen",False)
        self.root.attributes("-topmost",False)
        self.root.overrideredirect(False)
        self.mode=mode
        self.panel.pack_forget();self.bubble.pack_forget()
        if mode=="float":
            self.root.minsize(220,235)
            self.root.overrideredirect(True)
            self.root.attributes("-topmost",True)
            self.bubble.pack(fill="both",expand=True)
            self.root.geometry("+100+100")
            self.root.geometry(f"{self.bubble_width}x{self.bubble_height}+100+100")
        else:
            self.root.minsize(390, min(460,self.root.winfo_screenheight()-100))
            self.root.geometry(getattr(self,"normal_geometry","560x660"))
            self.panel.pack(fill="both",expand=True,padx=18,pady=10)
            if mode=="full":self.root.attributes("-fullscreen",True)
    def resize_start(self,e):
        self.resize_origin=(e.x_root,e.y_root,self.root.winfo_width(),self.root.winfo_height())
    def resize_drag(self,e):
        x,y,w,h=self.resize_origin
        self.bubble_width=max(220,min(self.root.winfo_screenwidth()-self.root.winfo_x(),w+e.x_root-x))
        self.bubble_height=max(235,min(self.root.winfo_screenheight()-self.root.winfo_y()-8,h+e.y_root-y))
        self.root.geometry(f"{self.bubble_width}x{self.bubble_height}")
    def scale_bubble(self,e):
        if self.mode!="float":return
        self.small.configure(font=("Segoe UI",max(20,min(85,int(min(e.width*.16,(e.height-175)*.65)))),"bold"))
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
        if self.stream_clock is not None:self.stream_clock.configure(fg=color)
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
        self.stop();self.close_stream();self.root.destroy()

if __name__=="__main__":
    app=Timer()
    app.open_stream()
    app.root.mainloop()
