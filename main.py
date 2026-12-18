"""PY CALCULATOR - Android app."""
__version__ = "0.1.0"
import os
from kivy.app import App
from kivy.core.window import Window
from kivy.metrics import dp
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.button import Button
from kivy.uix.gridlayout import GridLayout
from kivy.uix.label import Label
from kivy.uix.scrollview import ScrollView
from kivy.uix.textinput import TextInput

from calculator import calculate
from history import History

NAVY = (0.035, 0.055, 0.12, 1)
PANEL = (0.075, 0.105, 0.20, 1)
BLUE = (0.12, 0.35, 0.78, 1)
TEXT = (0.93, 0.96, 1, 1)
MUTED = (0.60, 0.68, 0.82, 1)


class CalculatorScreen(BoxLayout):
    def __init__(self, **kwargs):
        super().__init__(orientation="vertical", padding=dp(14), spacing=dp(9), **kwargs)
        self.history = History()
        self.expression = TextInput(
            text="", hint_text="اكتب العملية الحسابية",
            multiline=False, size_hint_y=None, height=dp(62),
            font_size="25sp", foreground_color=TEXT,
            hint_text_color=MUTED, background_color=PANEL,
            cursor_color=TEXT, padding=dp(12),
        )
        self.add_widget(Label(
            text="PY CALCULATOR", size_hint_y=None, height=dp(38),
            font_size="21sp", bold=True, color=TEXT,
        ))
        self.add_widget(self.expression)
        self.result = Label(
            text="0", size_hint_y=None, height=dp(52),
            font_size="27sp", color=(0.35, 0.68, 1, 1),
            halign="right", valign="middle",
        )
        self.result.bind(size=lambda obj, value: setattr(obj, "text_size", value))
        self.add_widget(self.result)

        keys = [
            ["sin(", "cos(", "tan(", "√("],
            ["asin(", "acos(", "atan(", "log("],
            ["ln(", "π", "e", "fact("],
            ["(", ")", "^", "÷"],
            ["7", "8", "9", "×"],
            ["4", "5", "6", "−"],
            ["1", "2", "3", "+"],
            ["±", "0", ".", "⌫"],
            ["AC", "%", "Ans", "="],
        ]
        grid = GridLayout(cols=4, spacing=dp(7), size_hint_y=0.68)
        for row in keys:
            for key in row:
                button = Button(
                    text=key, font_size="17sp", bold=True,
                    background_normal="", background_color=BLUE if key == "=" else PANEL,
                    color=TEXT,
                )
                button.bind(on_release=self.press)
                grid.add_widget(button)
        self.add_widget(grid)

        header = Label(
            text="سجل العمليات", size_hint_y=None, height=dp(28),
            color=MUTED, halign="left",
        )
        header.bind(size=lambda obj, value: setattr(obj, "text_size", value))
        self.add_widget(header)
        self.history_view = BoxLayout(orientation="vertical", size_hint_y=None, spacing=dp(3))
        self.history_view.bind(minimum_height=self.history_view.setter("height"))
        scroll = ScrollView(size_hint_y=0.25, do_scroll_x=False)
        scroll.add_widget(self.history_view)
        self.add_widget(scroll)
        self.last_answer = ""
        self.refresh_history()

    def press(self, button):
        key = button.text
        current = self.expression.text
        if key == "AC":
            self.expression.text = ""
            self.result.text = "0"
        elif key == "⌫":
            self.expression.text = current[:-1]
        elif key == "=":
            self.solve()
        elif key == "Ans":
            self.expression.text += self.last_answer
        elif key == "π":
            self.expression.text += "pi"
        elif key == "√(":
            self.expression.text += "sqrt("
        elif key == "±":
            self.expression.text = "-" + current if current and not current.startswith("-") else current.lstrip("-")
        elif key == "%":
            self.expression.text += "/100"
        elif key == "×":
            self.expression.text += "*"
        elif key == "÷":
            self.expression.text += "/"
        elif key == "−":
            self.expression.text += "-"
        else:
            self.expression.text += key

    def solve(self):
        expression = self.expression.text
        try:
            value = calculate(expression)
            formatted = f"{value:.12g}" if isinstance(value, float) else str(value)
            self.result.text = formatted
            self.last_answer = formatted
            self.history.add(expression, formatted)
            self.refresh_history()
        except Exception as error:
            self.result.text = str(error)[:48]

    def refresh_history(self):
        self.history_view.clear_widgets()
        for expression, result, created in self.history.latest(12):
            item = Button(
                text=f"{expression}  =  {result}",
                size_hint_y=None, height=dp(34), font_size="13sp",
                halign="left", background_normal="", background_color=PANEL,
                color=TEXT,
            )
            item.bind(on_release=lambda btn, value=expression: self.reuse(value))
            self.history_view.add_widget(item)

    def reuse(self, expression):
        self.expression.text = expression

    def on_parent(self, *_):
        Window.clearcolor = NAVY


class PYCalculatorApp(App):
    title = "PY CALCULATOR"

    def build(self):
        Window.clearcolor = NAVY
        return CalculatorScreen()

    def on_stop(self):
        if self.root and hasattr(self.root, "history"):
            self.root.history.close()


if __name__ == "__main__":
    PYCalculatorApp().run()
