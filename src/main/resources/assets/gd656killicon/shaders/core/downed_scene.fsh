#version 150
uniform sampler2D Sampler0;
uniform vec3 SceneTint;
uniform vec4 Effect;
uniform vec2 Texel;
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec2 p=(texCoord-.5)*vec2(1.18,1.0);
    float edge=smoothstep(.16,.69,length(p));
    vec2 stepUv=Texel*Effect.w*edge;
    vec3 scene=texture(Sampler0,texCoord).rgb*.5;
    scene+=(texture(Sampler0,texCoord+vec2(stepUv.x,0)).rgb+texture(Sampler0,texCoord-vec2(stepUv.x,0)).rgb
           +texture(Sampler0,texCoord+vec2(0,stepUv.y)).rgb+texture(Sampler0,texCoord-vec2(0,stepUv.y)).rgb)*.125;
    float luma=dot(scene,vec3(.2126,.7152,.0722));
    scene=mix(vec3(luma),scene,Effect.x);
    scene=mix(scene,SceneTint,edge*(Effect.y+Effect.z));
    scene*=1.-edge*Effect.y*.52;
    fragColor=vec4(scene,1.0);
}
