grammar Ru;

programa
 : bloque EOF
 ;

bloque
 : sentencia*
 ;

sentencia
 : asignacion
 | declaracion
 | definicion_funcion
 | llamada_funcion_PC
 | retorno
 | sentencia_if
 | sentencia_while
 | sentencia_for
 | log
 | imprimir
 | OTRO {System.err.println("caracter desconocido: " + $OTRO.text);}
 ;

asignacion
 : ID ASIGNA expr PTOCOMA
 ;

asignacion_simple
 : ID ASIGNA expr
 ;

 declaracion
 : VAR ID (ASIGNA expr)? PTOCOMA
 ;

declaracion_for
: VAR ID (ASIGNA expr)?
;

 definicion_funcion
 : FUNCION ID APAR parametros? CPAR bloque_de_sentencia
 ;

 parametros
 : ID (',' ID)*
 ;

 argumentos
 : expr (',' expr)*
 ;

retorno
: RETURN expr PTOCOMA
;

sentencia_for
 : FOR APAR (declaracion_for | asignacion_simple)? PTOCOMA expr? PTOCOMA actualizacion? CPAR bloque_de_sentencia
 ;

sentencia_if
 : IF bloque_condicional (ELSE IF bloque_condicional)* (ELSE bloque_de_sentencia)?
 ;

bloque_condicional
 : APAR expr CPAR bloque_de_sentencia
 ;

bloque_de_sentencia
 : ALLAVE bloque CLLAVE
 | sentencia
 ;

sentencia_while
 : WHILE expr bloque_de_sentencia
 ;

actualizacion
 : (asignacion_simple
   | incremento
   | decremento
   | expr
   ) (',' (asignacion_simple | incremento | decremento | expr))*
 ;

 incremento
  : ID '++'
  ;

 decremento
  : ID '--'
  ;


log
 : LOG expr PTOCOMA
 ;

imprimir
: IMPRIMIR expr PTOCOMA
;

llamada_funcion
: ID APAR argumentos? CPAR
;

llamada_funcion_PC
: llamada_funcion PTOCOMA
;

expr
 : expr POW<assoc=right> expr                      #powExpr
 | MENOS expr                                      #MenosUnarioExpr
 | NOT expr                                        #notExpr
 | expr op=(MULT | DIV | MOD) expr                 #multiplicacionExpr
 | expr op=(MAS | MENOS) expr                      #aditivaExpr
 | expr op=(MAYIG | MENIG | MENORQ | MAYORQ) expr  #relacionalExpr
 | expr op=(IGUAL | DIFQ) expr                     #igualdadExpr
 | expr AND expr                                   #andExpr
 | expr OR expr                                    #orExpr
 | atomo                                           #atomExpr
 ;

atomo
 : llamada_funcion #llamadaFuncionExpr
 | APAR expr CPAR  #parExpr
 | (INT | FLOAT)   #numberAtom
 | (TRUE | FALSE)  #booleanAtom
 | ID              #idAtom
 | STRING          #stringAtom
 | NIL             #nilAtom
 ;

VAR : 'var';
FUNCION : 'funcion';
RETURN : 'retorna';

OR : '||';
AND : '&&';
IGUAL : '==';
DIFQ : '!=';
MAYORQ : '>';
MENORQ : '<';
MENIG : '<=';
MAYIG : '>=';
MAS : '+';
MENOS : '-';
MULT : '*';
DIV : '/';
MOD : '%';
POW : '^';
NOT : '!';

PTOCOMA : ';';
ASIGNA : '=';
APAR : '(';
CPAR : ')';
ALLAVE : '{';
CLLAVE : '}';

TRUE : 'true';
FALSE : 'false';
NIL : 'nil';
IF : 'if';
ELSE : 'else';
WHILE : 'while';

FOR : 'for';
LOG : 'log';

IMPRIMIR : 'imprime';

ID
 : [a-zA-Z_] [a-zA-Z_0-9]*
 ;

INT
 : [0-9]+
 ;

FLOAT
 : [0-9]+ '.' [0-9]*
 | '.' [0-9]+
 ;

STRING
 : '"' (~["\r\n] | '""')* '"'
 ;
COMENTARIO
 : '#' ~[\r\n]* -> skip
 ;
ESPACIO
 : [ \t\r\n] -> skip
 ;
OTRO
 : .
 ;
