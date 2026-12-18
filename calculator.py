"""Safe scientific expression evaluator for PY CALCULATOR."""
import ast
import math
import operator

_BINARY = {
    ast.Add: operator.add, ast.Sub: operator.sub,
    ast.Mult: operator.mul, ast.Div: operator.truediv,
    ast.Pow: operator.pow, ast.Mod: operator.mod,
}
_UNARY = {ast.UAdd: operator.pos, ast.USub: operator.neg}
_FUNCTIONS = {
    "sin": lambda x: math.sin(math.radians(x)),
    "cos": lambda x: math.cos(math.radians(x)),
    "tan": lambda x: math.tan(math.radians(x)),
    "asin": lambda x: math.degrees(math.asin(x)),
    "acos": lambda x: math.degrees(math.acos(x)),
    "atan": lambda x: math.degrees(math.atan(x)),
    "sqrt": math.sqrt, "log": math.log10, "ln": math.log,
    "abs": abs, "floor": math.floor, "ceil": math.ceil,
}
_CONSTANTS = {"pi": math.pi, "e": math.e}


def _evaluate(node):
    if isinstance(node, ast.Expression):
        return _evaluate(node.body)
    if isinstance(node, ast.Constant) and type(node.value) in (int, float):
        return node.value
    if isinstance(node, ast.BinOp) and type(node.op) in _BINARY:
        left, right = _evaluate(node.left), _evaluate(node.right)
        if isinstance(node.op, ast.Pow) and abs(right) > 100:
            raise ValueError("Exponent is too large")
        result = _BINARY[type(node.op)](left, right)
        if isinstance(result, complex) or not math.isfinite(result):
            raise ValueError("Result is outside the supported range")
        return result
    if isinstance(node, ast.UnaryOp) and type(node.op) in _UNARY:
        return _UNARY[type(node.op)](_evaluate(node.operand))
    if isinstance(node, ast.Name) and node.id in _CONSTANTS:
        return _CONSTANTS[node.id]
    if isinstance(node, ast.Call) and isinstance(node.func, ast.Name):
        name = node.func.id
        if name == "fact":
            if len(node.args) != 1:
                raise ValueError("factorial takes one argument")
            value = _evaluate(node.args[0])
            if not float(value).is_integer() or not 0 <= value <= 170:
                raise ValueError("Factorial requires an integer from 0 to 170")
            return math.factorial(int(value))
        if name not in _FUNCTIONS or len(node.args) != 1:
            raise ValueError("Unsupported function")
        return _FUNCTIONS[name](_evaluate(node.args[0]))
    raise ValueError("Invalid expression")


def calculate(expression):
    """Evaluate a mathematical expression without eval() or arbitrary code."""
    expression = expression.strip().replace("^", "**").replace("×", "*").replace("÷", "/")
    if not expression or len(expression) > 240:
        raise ValueError("Enter a valid expression")
    try:
        tree = ast.parse(expression, mode="eval")
        if sum(1 for _ in ast.walk(tree)) > 100:
            raise ValueError("Expression is too complex")
        result = _evaluate(tree)
        if isinstance(result, float) and not math.isfinite(result):
            raise ValueError("Invalid result")
        return result
    except (SyntaxError, ZeroDivisionError, OverflowError, ValueError) as exc:
        raise ValueError(str(exc) or "Calculation error") from exc
