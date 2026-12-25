package com.inkora.ink;
import java.util.Locale;
/** Small deterministic calculator grammar; does not execute code. */
public final class MathExpression {
 private final String s;private final boolean degrees;private int i;
 private MathExpression(String input,boolean degrees){if(input.length()>512)throw new IllegalArgumentException("Expression too long");s=input.toLowerCase(Locale.ROOT).replace('×','*').replace('÷','/').replace('−','-');this.degrees=degrees;}
 public static double calculate(String input,boolean degrees){MathExpression p=new MathExpression(input,degrees);double x=p.sum();p.space();if(p.i!=p.s.length()||!Double.isFinite(x))throw new IllegalArgumentException("Invalid or undefined result");return x;}
 void space(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}boolean eat(char c){space();if(i<s.length()&&s.charAt(i)==c){i++;return true;}return false;}
 double sum(){double x=product();for(;;){if(eat('+'))x+=product();else if(eat('-'))x-=product();else return x;}}
 double product(){double x=unary();for(;;){if(eat('*'))x*=unary();else if(eat('/'))x/=unary();else return x;}}
 double unary(){if(eat('+'))return unary();if(eat('-'))return -unary();return power();}
 double power(){double x=primary();if(eat('^'))x=Math.pow(x,unary());return x;}
 double primary(){space();if(eat('(')){double x=sum();if(!eat(')'))throw new IllegalArgumentException("Missing )");return x;}int start=i;while(i<s.length()&&(Character.isDigit(s.charAt(i))||s.charAt(i)=='.'))i++;if(i>start)return Double.parseDouble(s.substring(start,i));while(i<s.length()&&Character.isLetter(s.charAt(i)))i++;if(i==start)throw new IllegalArgumentException("Expected number");String name=s.substring(start,i);if(name.equals("pi")||name.equals("π"))return Math.PI;if(name.equals("e"))return Math.E;if(!eat('('))throw new IllegalArgumentException("Expected (");double x=sum();if(!eat(')'))throw new IllegalArgumentException("Missing )");double angle=degrees?Math.toRadians(x):x;switch(name){case "sin":return Math.sin(angle);case "cos":return Math.cos(angle);case "tan":return Math.tan(angle);case "sqrt":return Math.sqrt(x);case "ln":return Math.log(x);case "log":return Math.log10(x);case "exp":return Math.exp(x);case "abs":return Math.abs(x);default:throw new IllegalArgumentException("Unknown function");}}
}
