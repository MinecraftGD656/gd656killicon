#version 150
uniform sampler2D Sampler0;
uniform vec2 BlurStep;
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec4 color=texture(Sampler0,texCoord)*0.227027;
    color+=(texture(Sampler0,texCoord+BlurStep*1.384615)+texture(Sampler0,texCoord-BlurStep*1.384615))*0.316216;
    color+=(texture(Sampler0,texCoord+BlurStep*3.230769)+texture(Sampler0,texCoord-BlurStep*3.230769))*0.070270;
    fragColor=color;
}
