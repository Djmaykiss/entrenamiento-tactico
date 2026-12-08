"""Test-only shared UI launcher. Runs a loopback server, never publishes."""
import contextlib, functools, http.server, pathlib, sys, threading, webbrowser, tkinter as tk
root_dir = pathlib.Path(getattr(sys, "_MEIPASS", pathlib.Path(__file__).resolve().parent.parent))
web_dir = root_dir / "web"
class Handler(http.server.SimpleHTTPRequestHandler):
    def log_message(self, *_): pass
    def end_headers(self):
        self.send_header("Cache-Control", "no-store")
        super().end_headers()
server = http.server.ThreadingHTTPServer(("127.0.0.1", 8765), functools.partial(Handler, directory=str(web_dir)))
url = "http://127.0.0.1:8765/entrenar.html"
threading.Thread(target=server.serve_forever, daemon=True).start()
root = tk.Tk()
root.title("Entrenamiento Táctico — Pruebas")
root.geometry("390x180")
tk.Label(root, text="Versión de pruebas local\nMantén esta ventana abierta.", pady=15).pack()
tk.Button(root, text="Abrir entrenador", command=lambda:webbrowser.open(url)).pack(pady=8)
def close():
    server.shutdown()
    server.server_close()
    root.destroy()
root.protocol("WM_DELETE_WINDOW", close)
root.after(200, lambda:webbrowser.open(url))
root.mainloop()
