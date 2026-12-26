#version 150
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform vec2 TexelStep;
uniform float Outline;
in vec2 texCoord;
in vec4 vertexColor;
out vec4 fragColor;
void main(){
 float core=texture(Sampler0,texCoord).a;
 if(Outline>0.5){
  float edge=core;
  edge=max(edge,texture(Sampler0,texCoord+vec2(1.5,0.0)*TexelStep).a);
  edge=max(edge,texture(Sampler0,texCoord-vec2(1.5,0.0)*TexelStep).a);
  edge=max(edge,texture(Sampler0,texCoord+vec2(0.0,1.5)*TexelStep).a);
  edge=max(edge,texture(Sampler0,texCoord-vec2(0.0,1.5)*TexelStep).a);
  float alpha=core+(1.0-core)*edge*0.78;
  fragColor=vec4(mix(vec3(0.025,0.04,0.045),vertexColor.rgb,core/max(alpha,0.001)),alpha*vertexColor.a)*ColorModulator;
  return;
 }
 float halo=0.0;
 for(int y=-1;y<=1;y++)for(int x=-1;x<=1;x++)halo+=texture(Sampler0,texCoord+vec2(x,y)*TexelStep).a/9.0;
 fragColor=vec4(vertexColor.rgb,max(core,halo*0.28)*vertexColor.a)*ColorModulator;
}
