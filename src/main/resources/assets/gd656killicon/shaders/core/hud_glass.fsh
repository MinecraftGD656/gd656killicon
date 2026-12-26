#version 150
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform vec4 PanelUv;
uniform vec2 EdgeFade;
in vec2 texCoord;
in vec4 vertexColor;
out vec4 fragColor;
void main(){
 vec2 p=(texCoord-PanelUv.xy)/(PanelUv.zw-PanelUv.xy);
 vec2 edge=smoothstep(vec2(0.0),EdgeFade,min(p,vec2(1.0)-p));
 vec4 color=texture(Sampler0,texCoord)*vertexColor*ColorModulator;
 color.a*=edge.x*edge.y;fragColor=color;
}
