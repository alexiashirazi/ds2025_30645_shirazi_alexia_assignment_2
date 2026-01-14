import React, { useEffect, useRef, useState, useMemo } from "react";
import { fetchUsers } from "../api/UsersApi";
import { fetchDevices, getUsersForDevice } from "../api/DeviceApi";
import { mapUserDevices, unmapUserDevice } from "../api/UserDeviceApi";
import { User } from "../types/User";
import { Device } from "../types/Device";
import "../assets/ManageLinks.css"; // Asigură-te că aceasta este calea corectă

type Rect = { left: number; top: number; width: number; height: number };

export default function ManageLinks() {
  const [users, setUsers] = useState<User[]>([]);
  const [devices, setDevices] = useState<Device[]>([]);
  const [selectedUser, setSelectedUser] = useState<string | null>(null);
  const [selectedDevice, setSelectedDevice] = useState<string | null>(null);
  const [links, setLinks] = useState<Record<string, string>>({}); // userId -> deviceId

  const userRefs = useRef<Record<string, HTMLDivElement | null>>({});
  const deviceRefs = useRef<Record<string, HTMLDivElement | null>>({});

  const [anim, setAnim] = useState<{
    active: boolean;
    userRect?: Rect;
    deviceRect?: Rect;
    center?: { x: number; y: number };
    started?: boolean;
  }>({ active: false });

  const linkedDeviceIdsSet = useMemo(() => {
    return new Set(Object.values(links));
  }, [links]);

  useEffect(() => {
    (async () => {
      try {
        const [u, d] = await Promise.all([fetchUsers(), fetchDevices()]);
        setUsers(u);
        setDevices(d);

        try {
          const perDeviceUsers = await Promise.all(
            d.map((dev) => getUsersForDevice(dev.id))
          );
          const newLinks: Record<string, string> = {};
          perDeviceUsers.forEach((usersForDevice, idx) => {
            const devId = d[idx].id;
            usersForDevice.forEach((uDto) => {
              newLinks[uDto.id] = devId;
            });
          });
          setLinks(newLinks);
        } catch (mapErr) {
          console.error("Failed to load existing device-user mappings", mapErr);
        }
      } catch (err) {
        console.error(err);
      }
    })();
  }, []);

  function getRect(el: HTMLElement | null) {
    if (!el) return null;
    const r = el.getBoundingClientRect();
    return {
      left: r.left,
      top: r.top,
      width: r.width,
      height: r.height,
    } as Rect;
  }

  const handleLink = () => {
    if (!selectedUser || !selectedDevice) return;
    const sUser = selectedUser;
    const sDevice = selectedDevice;

    const uEl = userRefs.current[sUser];
    const dEl = deviceRefs.current[sDevice];
    const ur = getRect(uEl as HTMLElement);
    const dr = getRect(dEl as HTMLElement);
    if (!ur || !dr) return;
    const center = { x: window.innerWidth / 2, y: window.innerHeight / 2 };
    setAnim({
      active: true,
      userRect: ur,
      deviceRect: dr,
      center,
      started: false,
    });
    requestAnimationFrame(() =>
      requestAnimationFrame(() => setAnim((a) => ({ ...a, started: true })))
    );
    setTimeout(async () => {
      try {
        const currentlyMapped = links[sUser];
        if (currentlyMapped === sDevice) {
          await unmapUserDevice(sUser, sDevice);
          setLinks((prev) => {
            const copy = { ...prev };
            delete copy[sUser];
            return copy;
          });
        } else {
          await mapUserDevices(sUser, sDevice);
          setLinks((prev) => ({ ...prev, [sUser]: sDevice }));
        }
      } catch (err) {
        console.error("Failed to map/unmap user-device", err);
      } finally {
        setAnim({ active: false });
        setSelectedUser(null);
        setSelectedDevice(null);
      }
    }, 900);
  };

  return (
    <div className="manage-links-page">
      <div className="lists-wrap">
        <div className="list-col users-col">
          <h3>Users</h3>
          <div className="card-list">
            {users.map((u) => (
              <div
                key={u.id}
                ref={(el) => {
                  userRefs.current[u.id] = el;
                }}
                className={`link-card ${
                  selectedUser === u.id ? "selected" : ""
                }`}
                onClick={() => setSelectedUser(u.id)}
              >
                <div className="link-card-main">
                  <div className="link-name">{u.username}</div>
                  <div className="link-sub">Age {u.age}</div>
                </div>
                <div className="link-badge">{links[u.id] ? "❤️" : ""}</div>
              </div>
            ))}
          </div>
        </div>

        <div className="actions-col">
          <button
            className={`link-btn ${
              selectedUser && selectedDevice ? "ready" : ""
            }`}
            onClick={handleLink}
            disabled={!selectedUser || !selectedDevice}
          >
            Link
          </button>
        </div>

        <div className="list-col devices-col">
          <h3>Devices</h3>
          <div className="card-list">
            {devices.map((d) => (
              <div
                key={d.id}
                ref={(el) => {
                  deviceRefs.current[d.id] = el;
                }}
                className={`link-card ${
                  selectedDevice === d.id ? "selected" : ""
                }`}
                onClick={() => setSelectedDevice(d.id)}
              >
                <div className="link-card-main">
                  <div className="link-name">{d.name}</div>
                  <div className="link-sub">Max {d.max_value}</div>
                </div>
                <div className="link-badge">
                  {linkedDeviceIdsSet.has(d.id) ? "❤️" : ""}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* animation layer */}
      {anim.active && anim.userRect && anim.deviceRect && anim.center && (
        <div className="anim-layer">
          <div
            className={`anim-card user ${anim.started ? "move" : ""}`}
            style={{
              left: anim.userRect.left,
              top: anim.userRect.top,
              width: anim.userRect.width,
              height: anim.userRect.height,
              transform: anim.started
                ? `translate(${
                    anim.center.x -
                    (anim.userRect.left + anim.userRect.width / 2)
                  }px, ${
                    anim.center.y -
                    (anim.userRect.top + anim.userRect.height / 2)
                  }px) scale(0.6)`
                : undefined,
            }}
          />

          <div
            className={`anim-card device ${anim.started ? "move" : ""}`}
            style={{
              left: anim.deviceRect.left,
              top: anim.deviceRect.top,
              width: anim.deviceRect.width,
              height: anim.deviceRect.height,
              transform: anim.started
                ? `translate(${
                    anim.center.x -
                    (anim.deviceRect.left + anim.deviceRect.width / 2)
                  }px, ${
                    anim.center.y -
                    (anim.deviceRect.top + anim.deviceRect.height / 2)
                  }px) scale(0.6)`
                : undefined,
            }}
          />

          {/* Cute Heart Flying */}
          <div
            className={`anim-heart ${anim.started ? "pop" : ""}`}
            style={{
              left: anim.started
                ? anim.deviceRect.left + anim.deviceRect.width / 2 - 24
                : anim.userRect.left + anim.userRect.width / 2 - 24,
              top: anim.started
                ? anim.deviceRect.top + anim.deviceRect.height / 2 - 24
                : anim.userRect.top + anim.userRect.height / 2 - 24,
              transition: "all 600ms cubic-bezier(.2,.8,.25,1)",
            }}
          />
        </div>
      )}
    </div>
  );
}
